package com.example.teatr;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.teatr.adapters.SeatAdapter;
import com.example.teatr.api.SupabaseApi;
import com.example.teatr.models.Booking;
import com.example.teatr.models.Seat;
import com.example.teatr.models.Session;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookingActivity extends AppCompatActivity {

    private long playId;
    private List<Session> sessions;
    private Session selectedSession;
    private List<Seat> allSeats;
    private Set<Long> bookedSeatIds;
    private Set<Long> selectedSeatIds;
    private SeatAdapter seatAdapter;
    private RecyclerView rvSeats;
    private TextView tvSelectedInfo;
    private TextView tvTotalPrice;
    private Button btnConfirm;
    private double ticketPrice;
    private boolean submitting;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        playId = getIntent().getLongExtra("play_id", -1);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Выбор мест");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        ((TextView) findViewById(R.id.tv_performance_title)).setText(getIntent().getStringExtra("play_title"));
        tvSelectedInfo = findViewById(R.id.tv_selected_seats);
        tvTotalPrice = findViewById(R.id.tv_total_price);
        btnConfirm = findViewById(R.id.btn_confirm_booking);
        if (BuildConfig.DEMO) btnConfirm.setText("Оформить демобилеты");
        rvSeats = findViewById(R.id.rv_seats);

        selectedSeatIds = new HashSet<>();
        bookedSeatIds = new HashSet<>();

        loadSessions();
    }

    private void loadSessions() {
        SupabaseApi api = SupabaseClient.getInstance(this).getApi();
        String filter = "eq." + playId;
        Call<List<Session>> call = api.getSessionsByPlay(SupabaseClient.getAnonKey(), filter);
        call.enqueue(new Callback<List<Session>>() {
            @Override
            public void onResponse(Call<List<Session>> call, Response<List<Session>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    sessions = response.body();
                    showSessionPicker();
                } else {
                    Toast.makeText(BookingActivity.this, "Нет доступных сеансов", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onFailure(Call<List<Session>> call, Throwable t) {
                Toast.makeText(BookingActivity.this, "Ошибка загрузки сеансов", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void showSessionPicker() {
        if (isFinishing() || isDestroyed()) return;
        String[] items = new String[sessions.size()];
        for (int i = 0; i < sessions.size(); i++) {
            Session s = sessions.get(i);
            items[i] = SessionDate.display(s.getSessionDate()) + "   ·   " + s.getSessionTime() + "   ·   " + (int) s.getPrice() + " ₽";
        }

        new AlertDialog.Builder(this)
                .setTitle("Выберите дату и время")
                .setItems(items, (dialog, which) -> {
                    selectedSession = sessions.get(which);
                    ticketPrice = selectedSession.getPrice();
                    ((TextView) findViewById(R.id.tv_session_summary)).setText(items[which]);
                    loadHallAndSeats();
                })
                .setOnCancelListener(dialog -> finish())
                .setNegativeButton("Отмена", (dialog, which) -> finish())
                .show();
    }

    private void loadHallAndSeats() {
        long hallId = selectedSession.getHallId();
        SupabaseApi api = SupabaseClient.getInstance(this).getApi();
        Call<List<Seat>> seatsCall = api.getSeatsByHall(SupabaseClient.getAnonKey(), "eq." + hallId, "row_num,seat_num");
        seatsCall.enqueue(new Callback<List<Seat>>() {
            @Override
            public void onResponse(Call<List<Seat>> call, Response<List<Seat>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allSeats = response.body();
                    loadBookedSeats();
                } else {
                    Toast.makeText(BookingActivity.this, "Ошибка загрузки схемы зала", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Seat>> call, Throwable t) {
                Toast.makeText(BookingActivity.this, "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadBookedSeats() {
        SupabaseApi api = SupabaseClient.getInstance(this).getApi();
        Call<List<Booking>> call = api.getBookingsForSession(SupabaseClient.getAnonKey(), "eq." + selectedSession.getId());
        call.enqueue(new Callback<List<Booking>>() {
            @Override
            public void onResponse(Call<List<Booking>> call, Response<List<Booking>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    availabilityError();
                    return;
                }
                bookedSeatIds.clear();
                for (Booking booking : response.body()) {
                    if (booking.getStatusId() != 3) bookedSeatIds.add(booking.getSeatId());
                }
                selectedSeatIds.removeAll(bookedSeatIds);
                submitting = false;
                setupSeatGrid();
            }

            @Override
            public void onFailure(Call<List<Booking>> call, Throwable t) {
                availabilityError();
            }
        });
    }

    private void availabilityError() {
        if (isFinishing() || isDestroyed()) return;
        btnConfirm.setEnabled(false);
        new AlertDialog.Builder(this).setMessage("Не удалось проверить свободные места")
                .setPositiveButton("Повторить", (dialog, which) -> loadBookedSeats())
                .setNegativeButton("Назад", (dialog, which) -> finish())
                .setOnCancelListener(dialog -> finish()).show();
    }

    private void setupSeatGrid() {
        for (Seat seat : allSeats) {
            seat.setBookedForThisSession(bookedSeatIds.contains(seat.getId()));
        }

        seatAdapter = new SeatAdapter(allSeats, selectedSeatIds, seat -> {
            if (submitting) return;
            if (seat.isBookedForThisSession()) {
                Toast.makeText(BookingActivity.this, "Место уже занято", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedSeatIds.contains(seat.getId())) {
                selectedSeatIds.remove(seat.getId());
                Log.d("Booking", "Место отменено: " + seat.getId());
            } else {
                selectedSeatIds.add(seat.getId());
                Log.d("Booking", "Выбрано место: " + seat.getId());
            }

            updateTotalPrice();
            seatAdapter.notifyDataSetChanged();
        });

        rvSeats.setLayoutManager(new GridLayoutManager(this, 11));
        rvSeats.setAdapter(seatAdapter);

        updateTotalPrice();
        btnConfirm.setOnClickListener(v -> confirmBooking());
    }

    private void updateTotalPrice() {
        int seatCount = selectedSeatIds.size();
        double total = seatCount * ticketPrice;

        StringBuilder seatsBuilder = new StringBuilder();
        for (Seat seat : allSeats) {
            if (selectedSeatIds.contains(seat.getId())) {
                if (seatsBuilder.length() > 0) {
                    seatsBuilder.append(", ");
                }
                seatsBuilder.append(seat.getRowNum()).append(" ряд, место ").append(seat.getSeatNum());
            }
        }

        String selectedText;
        if (seatCount == 0) {
            selectedText = "Места не выбраны";
        } else {
            selectedText = "Выбрано мест: " + seatCount + " (" + seatsBuilder + ")";
        }

        tvSelectedInfo.setText(selectedText);
        tvTotalPrice.setText(String.format(Locale.ROOT, "Итого: %.0f ₽", total));
        btnConfirm.setEnabled(seatCount > 0);
    }

    private void confirmBooking() {
        if (selectedSeatIds == null || selectedSeatIds.isEmpty()) {
            Toast.makeText(this, "Выберите место", Toast.LENGTH_SHORT).show();
            return;
        }

        btnConfirm.setEnabled(false);

        String userId = SupabaseClient.getInstance(this).getUserId();
        if (userId == null) {
            Toast.makeText(this, "Ошибка авторизации", Toast.LENGTH_SHORT).show();
            btnConfirm.setEnabled(true);
            return;
        }

        submitting = true;
        List<Booking> batch = new ArrayList<>();
        for (Long seatId : selectedSeatIds) {
            Booking booking = new Booking();
            booking.setUserId(userId);
            booking.setSessionId(selectedSession.getId());
            booking.setSeatId(seatId);
            booking.setStatusId(1L);
            booking.setPriceAtBooking(ticketPrice);
            booking.setBookingDate(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).format(new Date()));

            batch.add(booking);
        }
        SupabaseClient client = SupabaseClient.getInstance(this);
        client.getApi().createBookings(SupabaseClient.getAnonKey(), "Bearer " + client.getAccessToken(), batch)
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (isFinishing() || isDestroyed()) return;
                        if (response.isSuccessful()) {
                            Intent tickets = new Intent(BookingActivity.this, MainActivity.class);
                            tickets.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            tickets.putExtra("show_tickets", true);
                            startActivity(tickets);
                            finish();
                        } else {
                            Toast.makeText(BookingActivity.this, response.code() == 409
                                    ? "Место уже занято. Выберите другое"
                                    : "Не удалось оформить билеты", Toast.LENGTH_LONG).show();
                            loadBookedSeats();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        Toast.makeText(BookingActivity.this, "Проверьте заказ в разделе «Билеты»", Toast.LENGTH_LONG).show();
                        loadBookedSeats();
                    }
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
