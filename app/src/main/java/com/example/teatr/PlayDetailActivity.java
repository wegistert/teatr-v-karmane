package com.example.teatr;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.teatr.adapters.ReviewAdapter;
import com.example.teatr.api.SupabaseApi;
import com.example.teatr.models.Play;
import com.example.teatr.models.Review;
import com.example.teatr.models.Theater;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PlayDetailActivity extends AppCompatActivity {

    private long playId;
    private String playTitle;

    private TextView tvTitle, tvGenre, tvTheater, tvRating, tvDirector, tvDuration, tvAge, tvDescription, tvReviewsEmpty;
    private Button btnBuyTicket, btnAddReview;
    private ImageView ivPlayPoster;
    private RecyclerView rvReviews;

    private final List<Review> reviews = new ArrayList<>();
    private ReviewAdapter reviewAdapter;
    private Play currentPlay;

    private MenuItem favoriteMenuItem;
    private boolean isFavorite = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_play_detail);

        playId = getIntent().getLongExtra("play_id", -1);
        playTitle = getIntent().getStringExtra("play_title");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("О спектакле");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tvTitle = findViewById(R.id.tv_title);
        tvGenre = findViewById(R.id.tv_genre);
        tvTheater = findViewById(R.id.tv_theater);
        tvRating = findViewById(R.id.tv_rating);
        tvDirector = findViewById(R.id.tv_director);
        tvDuration = findViewById(R.id.tv_duration);
        tvAge = findViewById(R.id.tv_age);
        tvDescription = findViewById(R.id.tv_description);
        tvReviewsEmpty = findViewById(R.id.tv_reviews_empty);
        btnBuyTicket = findViewById(R.id.btn_buy_ticket);
        btnAddReview = findViewById(R.id.btn_add_review);
        ivPlayPoster = findViewById(R.id.iv_play_poster);
        rvReviews = findViewById(R.id.rv_reviews);

        reviewAdapter = new ReviewAdapter(reviews);
        rvReviews.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvReviews.setAdapter(reviewAdapter);

        loadPlayDetails();

        btnBuyTicket.setOnClickListener(v -> {
            Intent intent = new Intent(PlayDetailActivity.this, BookingActivity.class);
            intent.putExtra("play_id", playId);
            intent.putExtra("play_title", playTitle);
            startActivity(intent);
        });

        btnAddReview.setOnClickListener(v -> showAddReviewDialog());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_play_detail, menu);
        favoriteMenuItem = menu.findItem(R.id.action_favorite);
        updateFavoriteIcon();
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_favorite) {
            toggleFavorite();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void loadPlayDetails() {
        SupabaseApi api = SupabaseClient.getInstance(this).getApi();
        api.getPlayDetailsById(
                SupabaseClient.getAnonKey(),
                "eq." + playId,
                "*,theaters(id,name),reviews(id,user_id,play_id,rating,comment,created_at)"
        ).enqueue(new Callback<List<Play>>() {
            @Override
            public void onResponse(Call<List<Play>> call, Response<List<Play>> response) {
                if (isFinishing()) return;

                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    currentPlay = response.body().get(0);
                    bindPlay(currentPlay);
                    loadReviews();
                    checkIfFavorite();
                } else {
                    loadPlayDetailsFallback();
                }
            }

            @Override
            public void onFailure(Call<List<Play>> call, Throwable t) {
                if (isFinishing()) return;
                loadPlayDetailsFallback();
            }
        });
    }

    private void loadPlayDetailsFallback() {
        SupabaseApi api = SupabaseClient.getInstance(this).getApi();
        api.getPlayById(SupabaseClient.getAnonKey(), "eq." + playId).enqueue(new Callback<List<Play>>() {
            @Override
            public void onResponse(Call<List<Play>> call, Response<List<Play>> response) {
                if (isFinishing()) return;

                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    currentPlay = response.body().get(0);
                    bindPlay(currentPlay);
                    loadTheaterForPlay(currentPlay);
                    loadReviews();
                    checkIfFavorite();
                } else {
                    Toast.makeText(PlayDetailActivity.this, "Спектакль не найден", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onFailure(Call<List<Play>> call, Throwable t) {
                if (isFinishing()) return;
                Toast.makeText(PlayDetailActivity.this, "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void bindPlay(Play play) {
        playTitle = play.getTitle();
        tvTitle.setText(play.getTitle());
        tvGenre.setText(defaultText(play.getGenre(), "Не указан"));
        tvTheater.setText(defaultText(play.getTheaterName(), "Не указан"));
        tvDirector.setText("Режиссер: " + defaultText(play.getDirector(), "Не указан"));
        tvDuration.setText("Продолжительность: " + play.getDurationMin() + " мин.");
        tvAge.setText(defaultText(play.getAgeRestriction(), "0+"));
        tvDescription.setText(defaultText(play.getDescription(), "Описание отсутствует"));
        updateRating(play);

        int posterRes = getPosterResource(play.getId());
        ivPlayPoster.setImageResource(posterRes);
    }

    private void loadTheaterForPlay(Play play) {
        if (play.getTheaterId() <= 0) return;

        SupabaseApi api = SupabaseClient.getInstance(this).getApi();
        api.getTheaterById(SupabaseClient.getAnonKey(), "eq." + play.getTheaterId()).enqueue(new Callback<List<Theater>>() {
            @Override
            public void onResponse(Call<List<Theater>> call, Response<List<Theater>> response) {
                if (isFinishing()) return;
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    play.setTheater(response.body().get(0));
                    tvTheater.setText(defaultText(play.getTheaterName(), "Не указан"));
                }
            }

            @Override
            public void onFailure(Call<List<Theater>> call, Throwable t) {
            }
        });
    }

    private void loadReviews() {
        SupabaseApi api = SupabaseClient.getInstance(this).getApi();
        api.getReviewsByPlay(SupabaseClient.getAnonKey(), "eq." + playId, "created_at.desc").enqueue(new Callback<List<Review>>() {
            @Override
            public void onResponse(Call<List<Review>> call, Response<List<Review>> response) {
                if (isFinishing()) return;
                if (response.isSuccessful() && response.body() != null) {
                    reviews.clear();
                    reviews.addAll(response.body());
                    reviewAdapter.notifyDataSetChanged();

                    if (currentPlay != null) {
                        currentPlay.setReviews(new ArrayList<>(reviews));
                        updateRating(currentPlay);
                    }
                    updateReviewsEmptyState();
                }
            }

            @Override
            public void onFailure(Call<List<Review>> call, Throwable t) {
                updateReviewsEmptyState();
            }
        });
    }

    private void showAddReviewDialog() {
        String userId = SupabaseClient.getInstance(this).getUserId();
        String token = SupabaseClient.getInstance(this).getAccessToken();
        if (userId == null || token == null) {
            Toast.makeText(this, "Войдите в аккаунт", Toast.LENGTH_SHORT).show();
            return;
        }

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        content.setPadding(padding, 8, padding, 0);

        final int[] selectedRating = {5};
        LinearLayout starsLayout = new LinearLayout(this);
        starsLayout.setOrientation(LinearLayout.HORIZONTAL);
        starsLayout.setPadding(0, 0, 0, padding / 2);

        TextView[] stars = new TextView[5];
        for (int i = 0; i < stars.length; i++) {
            final int rating = i + 1;
            TextView star = new TextView(this);
            star.setText("★");
            star.setTextSize(36);
            star.setTextColor(getColor(R.color.primary_blue));
            star.setPadding(0, 0, 12, 0);
            star.setOnClickListener(v -> {
                selectedRating[0] = rating;
                updateStarPicker(stars, selectedRating[0]);
            });
            stars[i] = star;
            starsLayout.addView(star);
        }
        updateStarPicker(stars, selectedRating[0]);

        EditText commentInput = new EditText(this);
        commentInput.setHint("Ваш отзыв");
        commentInput.setMinLines(3);
        commentInput.setTextColor(getColor(R.color.black));
        commentInput.setHintTextColor(0xFF777777);

        content.addView(starsLayout);
        content.addView(commentInput);

        new AlertDialog.Builder(this)
                .setTitle("Оставить отзыв")
                .setView(content)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    submitReview(userId, token, selectedRating[0], commentInput.getText().toString().trim());
                })
                .show();
    }

    private void updateStarPicker(TextView[] stars, int selectedRating) {
        for (int i = 0; i < stars.length; i++) {
            stars[i].setTextColor(i < selectedRating ? getColor(R.color.primary_blue) : 0xFF9E9E9E);
        }
    }

    private void submitReview(String userId, String token, int rating, String comment) {
        Review review = new Review(userId, playId, rating, comment);
        SupabaseApi api = SupabaseClient.getInstance(this).getApi();
        api.createReview(SupabaseClient.getAnonKey(), "Bearer " + token, "return=minimal", review)
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (isFinishing()) return;
                        if (response.isSuccessful()) {
                            Toast.makeText(PlayDetailActivity.this, "Отзыв сохранен", Toast.LENGTH_SHORT).show();
                            loadReviews();
                        } else {
                            Toast.makeText(PlayDetailActivity.this, "Ошибка сохранения отзыва", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        if (isFinishing()) return;
                        Toast.makeText(PlayDetailActivity.this, "Сетевая ошибка: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void updateRating(Play play) {
        if (play.getRatingCount() == 0) {
            tvRating.setText("★ Нет оценок");
            return;
        }
        tvRating.setText(String.format(Locale.ROOT, "★ %.1f (%d)", play.getAverageRating(), play.getRatingCount()));
    }

    private void updateReviewsEmptyState() {
        boolean isEmpty = reviews.isEmpty();
        tvReviewsEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvReviews.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private String defaultText(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    private void toggleFavorite() {
        String userId = SupabaseClient.getInstance(this).getUserId();
        if (userId == null) {
            Toast.makeText(this, "Необходимо войти в аккаунт", Toast.LENGTH_SHORT).show();
            return;
        }
        if (isFavorite) {
            removeFromFavorites(userId);
        } else {
            addToFavorites(userId);
        }
    }

    private void checkIfFavorite() {
        String userId = SupabaseClient.getInstance(this).getUserId();
        String token = SupabaseClient.getInstance(this).getAccessToken();
        if (userId == null || token == null) return;

        SupabaseApi api = SupabaseClient.getInstance(this).getApi();
        api.isFavorite(
                SupabaseClient.getAnonKey(),
                "Bearer " + token,
                "eq." + userId,
                "eq." + playId
        ).enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (isFinishing()) return;
                isFavorite = response.isSuccessful() && response.body() != null && !response.body().isEmpty();
                updateFavoriteIcon();
            }

            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                if (isFinishing()) return;
                isFavorite = false;
                updateFavoriteIcon();
            }
        });
    }

    private void updateFavoriteIcon() {
        if (favoriteMenuItem != null) {
            favoriteMenuItem.setIcon(isFavorite ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border);
        }
    }

    private void addToFavorites(String userId) {
        Map<String, Object> fav = new HashMap<>();
        fav.put("user_id", userId);
        fav.put("play_id", playId);

        SupabaseApi api = SupabaseClient.getInstance(this).getApi();
        String token = SupabaseClient.getInstance(this).getAccessToken();

        api.addFavorite(SupabaseClient.getAnonKey(), "Bearer " + token, fav)
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            isFavorite = true;
                            updateFavoriteIcon();
                            Toast.makeText(PlayDetailActivity.this, "Добавлено в избранное", Toast.LENGTH_SHORT).show();
                        } else {
                            try {
                                String errorBody = response.errorBody().string();
                                Log.e("Favorites", "Server error: " + errorBody);
                            } catch (Exception ignored) {
                            }
                            Toast.makeText(PlayDetailActivity.this, "Ошибка: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Log.e("Favorites", "Network error", t);
                        Toast.makeText(PlayDetailActivity.this, "Сетевая ошибка: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void removeFromFavorites(String userId) {
        SupabaseApi api = SupabaseClient.getInstance(this).getApi();
        String token = SupabaseClient.getInstance(this).getAccessToken();

        api.removeFavorite(SupabaseClient.getAnonKey(), "Bearer " + token,
                        "eq." + userId, "eq." + playId)
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            isFavorite = false;
                            updateFavoriteIcon();
                            Toast.makeText(PlayDetailActivity.this, "Удалено из избранного", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(PlayDetailActivity.this, "Ошибка при удалении", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Toast.makeText(PlayDetailActivity.this, "Сетевая ошибка", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private int getPosterResource(long playId) {
        switch ((int) playId) {
            case 1: return R.drawable.poster_1;
            case 2: return R.drawable.poster_2;
            case 3: return R.drawable.poster_3;
            case 4: return R.drawable.poster_4;
            case 5: return R.drawable.poster_5;
            case 6: return R.drawable.poster_6;
            default: return R.drawable.default_poster;
        }
    }
}
