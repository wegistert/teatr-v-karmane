package com.example.teatr.fragments;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.teatr.PlayDetailActivity;
import com.example.teatr.R;
import com.example.teatr.SupabaseClient;
import com.example.teatr.adapters.BannerAdapter;
import com.example.teatr.adapters.HorizontalPosterAdapter;
import com.example.teatr.adapters.PlayAdapter;
import com.example.teatr.api.SupabaseApi;
import com.example.teatr.models.Play;
import com.example.teatr.models.Review;
import com.example.teatr.models.Session;
import com.example.teatr.models.Theater;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PosterFragment extends Fragment {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private PlayAdapter adapter;
    private final List<Play> allPlays = new ArrayList<>();
    private final List<Play> displayedPlays = new ArrayList<>();

    private String currentGenre = null;
    private String currentQuery = "";
    private int currentSort = 0;
    private String currentStartDate = null;
    private String currentEndDate = null;

    private RecyclerView rvHorizontalPoster;
    private HorizontalPosterAdapter horizontalAdapter;
    private final List<Play> popularPlays = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_poster, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        recyclerView = view.findViewById(R.id.recycler_view);
        progressBar = view.findViewById(R.id.progress_bar);

        androidx.appcompat.widget.SearchView searchView = view.findViewById(R.id.search_view);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PlayAdapter(displayedPlays, play -> {
            Intent intent = new Intent(getActivity(), PlayDetailActivity.class);
            intent.putExtra("play_id", play.getId());
            intent.putExtra("play_title", play.getTitle());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        if (com.example.teatr.BuildConfig.DEMO) {
            ((android.widget.TextView) view.findViewById(R.id.tv_mode)).setText("ДЕМО    ·    Локальная афиша");
        }
        setupChips(view);
        setupSearch(searchView);
        setupSortButton(view);
        setupBanners(view);
        loadPlays();
    }

    private void setupBanners(View view) {
        RecyclerView rvBanners = view.findViewById(R.id.rv_horizontal_banners);
        List<Integer> bannerImages = Arrays.asList(
                R.drawable.banner1,
                R.drawable.banner2,
                R.drawable.banner3
        );
        List<Long> playIds = Arrays.asList(1L, 2L, 3L);
        List<String> playTitles = Arrays.asList(
                "Джейн Эйр. На краю бездны",
                "Доктор Айболит",
                "Чайка"
        );

        BannerAdapter bannerAdapter = new BannerAdapter(bannerImages, playIds, playTitles, getContext());
        rvBanners.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rvBanners.setAdapter(bannerAdapter);
    }

    private void setupChips(View view) {
        Chip chipAll = view.findViewById(R.id.chip_all);
        Chip chipDrama = view.findViewById(R.id.chip_drama);
        Chip chipComedy = view.findViewById(R.id.chip_comedy);
        Chip chipBallet = view.findViewById(R.id.chip_ballet);
        Chip chipTragedy = view.findViewById(R.id.chip_tragedy);
        Chip[] chips = {chipAll, chipDrama, chipComedy, chipBallet, chipTragedy};

        View.OnClickListener listener = v -> {
            if (v == chipAll) {
                currentGenre = null;
            } else {
                currentGenre = ((Chip) v).getText().toString();
            }

            for (Chip chip : chips) {
                chip.setChecked(chip == v);
            }
            applyFilterAndSort();
        };

        for (Chip chip : chips) {
            chip.setOnClickListener(listener);
        }
    }

    private void setupSearch(androidx.appcompat.widget.SearchView searchView) {
        searchView.setOnQueryTextListener(new androidx.appcompat.widget.SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                currentQuery = query;
                applyFilterAndSort();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                currentQuery = newText;
                applyFilterAndSort();
                return true;
            }
        });
    }

    private void setupSortButton(View view) {
        Button btnSort = view.findViewById(R.id.btn_sort);
        btnSort.setOnClickListener(v -> {
            List<String> options = new ArrayList<>();
            options.add("Выбрать период");
            options.add("По названию (А-Я)");
            options.add("По продолжительности (возрастание)");
            if (currentStartDate != null || currentEndDate != null) {
                options.add("Сбросить период");
            }

            new AlertDialog.Builder(requireContext())
                    .setTitle("Сортировка и дата")
                    .setItems(options.toArray(new String[0]), (dialog, which) -> {
                        String selected = options.get(which);
                        if ("Выбрать период".equals(selected)) {
                            showStartDatePicker();
                        } else if ("По названию (А-Я)".equals(selected)) {
                            currentSort = 0;
                            applyFilterAndSort();
                        } else if ("По продолжительности (возрастание)".equals(selected)) {
                            currentSort = 1;
                            applyFilterAndSort();
                        } else {
                            currentStartDate = null;
                            currentEndDate = null;
                            btnSort.setText("Сортировка");
                            applyFilterAndSort();
                        }
                    })
                    .show();
        });
    }

    private void applyFilterAndSort() {
        List<Play> filtered = new ArrayList<>(allPlays);

        if (currentGenre != null) {
            filtered.removeIf(play -> !isSameGenre(play.getGenre(), currentGenre));
        }

        if (currentQuery != null && !currentQuery.trim().isEmpty()) {
            String q = currentQuery.trim().toLowerCase(Locale.ROOT);
            filtered.removeIf(play ->
                    !safe(play.getTitle()).toLowerCase(Locale.ROOT).contains(q) &&
                            !safe(play.getDirector()).toLowerCase(Locale.ROOT).contains(q)
            );
        }

        if (currentStartDate != null || currentEndDate != null) {
            filtered.removeIf(play -> !isInSelectedDateRange(play.getNearestSessionDate()));
        }

        switch (currentSort) {
            case 0:
                filtered.sort(Comparator.comparing(play -> safe(play.getTitle()).toLowerCase(Locale.ROOT)));
                break;
            case 1:
                filtered.sort(Comparator.comparingInt(Play::getDurationMin));
                break;
        }

        displayedPlays.clear();
        displayedPlays.addAll(filtered);
        adapter.notifyDataSetChanged();
    }

    private void showStartDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    String startDate = formatDate(year, month, dayOfMonth);
                    showEndDatePicker(startDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.setTitle("Дата с");
        dialog.show();
    }

    private void showEndDatePicker(String startDate) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    String endDate = formatDate(year, month, dayOfMonth);
                    if (endDate.compareTo(startDate) < 0) {
                        Toast.makeText(getContext(), "Конечная дата не может быть раньше начальной", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    currentStartDate = startDate;
                    currentEndDate = endDate;
                    Button btnSort = requireView().findViewById(R.id.btn_sort);
                    btnSort.setText(startDate + " - " + endDate);
                    applyFilterAndSort();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.setTitle("Дата по");
        dialog.show();
    }

    private String formatDate(int year, int month, int dayOfMonth) {
        return String.format(Locale.ROOT, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
    }

    private boolean isInSelectedDateRange(String sessionDate) {
        if (sessionDate == null || sessionDate.trim().isEmpty()) {
            return false;
        }
        if (currentStartDate != null && sessionDate.compareTo(currentStartDate) < 0) {
            return false;
        }
        if (currentEndDate != null && sessionDate.compareTo(currentEndDate) > 0) {
            return false;
        }
        return true;
    }

    private void loadPlays() {
        progressBar.setVisibility(View.VISIBLE);
        if (!isFragmentActive()) return;
        SupabaseApi api = SupabaseClient.getInstance(getContext()).getApi();
        api.getPlays(SupabaseClient.getAnonKey(), "*,theaters(id,name),reviews(rating)").enqueue(new Callback<List<Play>>() {
            @Override
            public void onResponse(Call<List<Play>> call, Response<List<Play>> response) {
                if (!isFragmentActive()) return;
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    allPlays.clear();
                    allPlays.addAll(response.body());
                    applyFilterAndSort();
                    loadSessionInfoForCards();
                    loadMissingTheaterNames();
                    loadReviewInfoForCards();
                } else {
                    loadPlaysFallback();
                }
            }

            @Override
            public void onFailure(Call<List<Play>> call, Throwable t) {
                if (!isFragmentActive()) return;
                progressBar.setVisibility(View.GONE);
                loadPlaysFallback();
            }
        });
    }

    private void loadPlaysFallback() {
        if (!isFragmentActive()) return;
        progressBar.setVisibility(View.VISIBLE);
        SupabaseApi api = SupabaseClient.getInstance(getContext()).getApi();
        api.getPlays(SupabaseClient.getAnonKey(), "*").enqueue(new Callback<List<Play>>() {
            @Override
            public void onResponse(Call<List<Play>> call, Response<List<Play>> response) {
                if (!isFragmentActive()) return;
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    allPlays.clear();
                    allPlays.addAll(response.body());
                    applyFilterAndSort();
                    loadSessionInfoForCards();
                    loadMissingTheaterNames();
                    loadReviewInfoForCards();
                } else {
                    Toast.makeText(getContext(), "Ошибка загрузки афиши", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Play>> call, Throwable t) {
                if (!isFragmentActive()) return;
                progressBar.setVisibility(View.GONE);
                Toast.makeText(getContext(), "Сетевая ошибка: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadSessionInfoForCards() {
        if (!isFragmentActive()) return;
        SupabaseApi api = SupabaseClient.getInstance(getContext()).getApi();
        for (Play play : allPlays) {
            api.getNearestSessionByPlay(
                    SupabaseClient.getAnonKey(),
                    "eq." + play.getId(),
                    "id,play_id,hall_id,session_date,session_time,price,halls(id,name,theaters(id,name))",
                    "session_date.asc,session_time.asc",
                    1
            ).enqueue(new Callback<List<Session>>() {
                @Override
                public void onResponse(Call<List<Session>> call, Response<List<Session>> response) {
                    if (!isFragmentActive()) return;
                    if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                        Session session = response.body().get(0);
                        play.setNearestSessionDate(session.getSessionDate());
                        play.setNearestSessionTime(session.getSessionTime());
                        applyFilterAndSort();
                    } else {
                        loadBasicSessionInfo(api, play);
                    }
                }

                @Override
                public void onFailure(Call<List<Session>> call, Throwable t) {
                    if (!isFragmentActive()) return;
                    loadBasicSessionInfo(api, play);
                }
            });
        }
    }

    private void loadBasicSessionInfo(SupabaseApi api, Play play) {
        if (!isFragmentActive()) return;
        api.getNearestSessionByPlay(
                SupabaseClient.getAnonKey(),
                "eq." + play.getId(),
                "*",
                "session_date.asc,session_time.asc",
                1
        ).enqueue(new Callback<List<Session>>() {
            @Override
            public void onResponse(Call<List<Session>> call, Response<List<Session>> response) {
                if (!isFragmentActive()) return;
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    Session session = response.body().get(0);
                    play.setNearestSessionDate(session.getSessionDate());
                    play.setNearestSessionTime(session.getSessionTime());
                    applyFilterAndSort();
                }
            }

            @Override
            public void onFailure(Call<List<Session>> call, Throwable t) {
                // Extra card data is optional; leave placeholders if it cannot be loaded.
            }
        });
    }

    private void loadMissingTheaterNames() {
        if (!isFragmentActive()) return;
        SupabaseApi api = SupabaseClient.getInstance(getContext()).getApi();
        for (Play play : allPlays) {
            if ((play.getTheaterName() == null || play.getTheaterName().trim().isEmpty()) && play.getTheaterId() > 0) {
                loadTheaterForPlay(api, play);
            }
        }
    }

    private void loadReviewInfoForCards() {
        if (!isFragmentActive()) return;
        SupabaseApi api = SupabaseClient.getInstance(getContext()).getApi();
        for (Play play : allPlays) {
            api.getReviewsByPlay(SupabaseClient.getAnonKey(), "eq." + play.getId(), "created_at.desc")
                    .enqueue(new Callback<List<Review>>() {
                        @Override
                        public void onResponse(Call<List<Review>> call, Response<List<Review>> response) {
                            if (!isFragmentActive()) return;
                            if (response.isSuccessful() && response.body() != null) {
                                play.setReviews(response.body());
                                adapter.notifyDataSetChanged();
                            }
                        }

                        @Override
                        public void onFailure(Call<List<Review>> call, Throwable t) {
                            // Rating is optional; leave "no ratings" if it cannot be loaded.
                        }
                    });
        }
    }

    private void loadTheaterForPlay(SupabaseApi api, Play play) {
        if (!isFragmentActive()) return;
        api.getTheaterById(
                SupabaseClient.getAnonKey(),
                "eq." + play.getTheaterId()
        ).enqueue(new Callback<List<Theater>>() {
            @Override
            public void onResponse(Call<List<Theater>> call, Response<List<Theater>> response) {
                if (!isFragmentActive()) return;
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    play.setTheater(response.body().get(0));
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<List<Theater>> call, Throwable t) {
                // Extra card data is optional; leave placeholders if it cannot be loaded.
            }
        });
    }

    private boolean isSameGenre(String playGenre, String selectedGenre) {
        return normalize(playGenre).equals(normalize(selectedGenre));
    }

    private String normalize(String value) {
        return safe(value).trim().toLowerCase(Locale.ROOT);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private boolean isFragmentActive() {
        Context context = getContext();
        return context != null && isAdded() && !isRemoving();
    }

    private void setupHorizontalList() {
        if (allPlays.size() > 5) {
            popularPlays.clear();
            popularPlays.addAll(allPlays.subList(0, Math.min(5, allPlays.size())));
        } else {
            popularPlays.addAll(allPlays);
        }
        horizontalAdapter = new HorizontalPosterAdapter(popularPlays, getContext());
        rvHorizontalPoster.setAdapter(horizontalAdapter);
    }
}
