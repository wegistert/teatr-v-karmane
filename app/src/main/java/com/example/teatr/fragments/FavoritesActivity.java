package com.example.teatr.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.teatr.PlayDetailActivity;
import com.example.teatr.R;
import com.example.teatr.SupabaseClient;
import com.example.teatr.adapters.PlayAdapter;
import com.example.teatr.api.SupabaseApi;
import com.example.teatr.models.Play;
import com.example.teatr.models.Review;
import com.example.teatr.models.Theater;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FavoritesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private PlayAdapter adapter;
    private final List<Play> favoritesList = new ArrayList<>();
    private SupabaseApi api;
    private String userId;
    private String token;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_favorites);

        recyclerView = findViewById(R.id.recycler_view);
        progressBar = findViewById(R.id.progress_bar);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new PlayAdapter(favoritesList, play -> {
            Intent intent = new Intent(FavoritesActivity.this, PlayDetailActivity.class);
            intent.putExtra("play_id", play.getId());
            intent.putExtra("play_title", play.getTitle());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        api = SupabaseClient.getInstance(this).getApi();
        userId = SupabaseClient.getInstance(this).getUserId();
        token = SupabaseClient.getInstance(this).getAccessToken();

        if (userId == null || token == null) {
            Toast.makeText(this, "Войдите в аккаунт", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadFavorites();
    }

    private void loadFavorites() {
        progressBar.setVisibility(View.VISIBLE);

        api.getFavorites(
                SupabaseClient.getAnonKey(),
                "Bearer " + token,
                "eq." + userId
        ).enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    List<Long> playIds = new ArrayList<>();
                    for (Map<String, Object> fav : response.body()) {
                        Object playIdObj = fav.get("play_id");
                        if (playIdObj instanceof Number) {
                            playIds.add(((Number) playIdObj).longValue());
                        }
                    }

                    if (!playIds.isEmpty()) {
                        loadPlaysByIds(playIds);
                    } else {
                        showNoFavorites();
                    }
                } else {
                    showNoFavorites();
                }
            }

            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(FavoritesActivity.this, "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadPlaysByIds(List<Long> ids) {
        String filter = buildInFilter(ids);
        api.getPlaysF(SupabaseClient.getAnonKey(), filter).enqueue(new Callback<List<Play>>() {
            @Override
            public void onResponse(Call<List<Play>> call, Response<List<Play>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    favoritesList.clear();
                    favoritesList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    loadMissingDetails();
                } else {
                    Toast.makeText(FavoritesActivity.this, "Ошибка загрузки спектаклей", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Play>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(FavoritesActivity.this, "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadMissingDetails() {
        for (Play play : favoritesList) {
            loadTheaterIfNeeded(play);
            loadReviews(play);
        }
    }

    private void loadTheaterIfNeeded(Play play) {
        if (play.getTheaterName() != null && !play.getTheaterName().trim().isEmpty()) return;
        if (play.getTheaterId() <= 0) return;

        api.getTheaterById(SupabaseClient.getAnonKey(), "eq." + play.getTheaterId()).enqueue(new Callback<List<Theater>>() {
            @Override
            public void onResponse(Call<List<Theater>> call, Response<List<Theater>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    play.setTheater(response.body().get(0));
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<List<Theater>> call, Throwable t) {
            }
        });
    }

    private void loadReviews(Play play) {
        api.getReviewsByPlay(SupabaseClient.getAnonKey(), "eq." + play.getId(), "created_at.desc").enqueue(new Callback<List<Review>>() {
            @Override
            public void onResponse(Call<List<Review>> call, Response<List<Review>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    play.setReviews(response.body());
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<List<Review>> call, Throwable t) {
            }
        });
    }

    private String buildInFilter(List<Long> ids) {
        StringBuilder idsStr = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) idsStr.append(",");
            idsStr.append(ids.get(i));
        }
        return "in.(" + idsStr + ")";
    }

    private void showNoFavorites() {
        progressBar.setVisibility(View.GONE);
        Toast.makeText(FavoritesActivity.this, "Нет избранных спектаклей", Toast.LENGTH_SHORT).show();
    }
}
