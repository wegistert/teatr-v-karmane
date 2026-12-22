package com.example.teatr.fragments;

import android.os.Bundle;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.teatr.R;
import com.example.teatr.TicketQrActivity;
import com.example.teatr.SupabaseClient;
import com.example.teatr.adapters.TicketAdapter;
import com.example.teatr.api.SupabaseApi;
import com.example.teatr.models.Booking;
import com.example.teatr.models.Play;
import com.example.teatr.models.Seat;
import com.example.teatr.models.Session;
import com.example.teatr.models.Ticket;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TicketsFragment extends Fragment {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView emptyState;
    private TicketAdapter adapter;
    private final List<Ticket> tickets = new ArrayList<>();
    private SupabaseApi api;
    private String userId;
    private String token;
    private int pendingTicketRequests = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tickets, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        recyclerView = view.findViewById(R.id.recycler_view);
        progressBar = view.findViewById(R.id.progress_bar);
        emptyState = view.findViewById(R.id.tv_empty_tickets);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new TicketAdapter(tickets, ticket -> {
            if (!ticket.isConfirmed()) {
                Toast.makeText(getContext(), "QR-код доступен только для подтвержденных билетов", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(requireContext(), TicketQrActivity.class);
            intent.putExtra("booking_id", ticket.getBookingId());
            intent.putExtra("play_title", ticket.getPlayTitle());
            intent.putExtra("play_genre", ticket.getPlayGenre());
            intent.putExtra("session_date", ticket.getSessionDate());
            intent.putExtra("session_time", ticket.getSessionTime());
            intent.putExtra("row_num", ticket.getRowNum());
            intent.putExtra("seat_num", ticket.getSeatNum());
            intent.putExtra("price", ticket.getPrice());
            intent.putExtra("status", ticket.getStatus());
            intent.putExtra("booking_date", ticket.getBookingDate());
            intent.putExtra("ticket_token", ticket.getTicketToken());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        SupabaseClient client = SupabaseClient.getInstance(requireContext());
        api = client.getApi();
        userId = client.getUserId();
        token = client.getAccessToken();

        if (userId == null || token == null) {
            showEmptyState("Войдите в аккаунт");
            return;
        }

        loadBookings();
    }

    private void loadBookings() {
        progressBar.setVisibility(View.VISIBLE);
        hideEmptyState();
        tickets.clear();
        adapter.notifyDataSetChanged();

        Call<List<Booking>> call = api.getUserBookings(
                SupabaseClient.getAnonKey(),
                "Bearer " + token,
                "eq." + userId,
                "*"
        );
        call.enqueue(new Callback<List<Booking>>() {
            @Override
            public void onResponse(Call<List<Booking>> call, Response<List<Booking>> response) {
                if (!isAdded() || getView() == null) return;
                if (response.isSuccessful() && response.body() != null) {
                    List<Booking> bookings = response.body();
                    if (bookings.isEmpty()) {
                        progressBar.setVisibility(View.GONE);
                        showEmptyState("У вас пока нет билетов");
                        return;
                    }

                    pendingTicketRequests = bookings.size();
                    for (Booking booking : bookings) {
                        fetchSessionForBooking(booking);
                    }
                } else {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(getContext(), "Ошибка загрузки билетов", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Booking>> call, Throwable t) {
                if (!isAdded() || getView() == null) return;
                progressBar.setVisibility(View.GONE);
                Toast.makeText(getContext(), "Сетевая ошибка: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void fetchSessionForBooking(Booking booking) {
        Call<List<Session>> call = api.getSessionById(SupabaseClient.getAnonKey(), "eq." + booking.getSessionId());
        call.enqueue(new Callback<List<Session>>() {
            @Override
            public void onResponse(Call<List<Session>> call, Response<List<Session>> response) {
                if (!isAdded() || getView() == null) return;
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    fetchPlayForBooking(booking, response.body().get(0));
                } else {
                    finishLoadingTicket();
                }
            }

            @Override
            public void onFailure(Call<List<Session>> call, Throwable t) {
                if (!isAdded() || getView() == null) return;
                finishLoadingTicket();
            }
        });
    }

    private void fetchPlayForBooking(Booking booking, Session session) {
        Call<List<Play>> call = api.getPlayById(SupabaseClient.getAnonKey(), "eq." + session.getPlayId());
        call.enqueue(new Callback<List<Play>>() {
            @Override
            public void onResponse(Call<List<Play>> call, Response<List<Play>> response) {
                if (!isAdded() || getView() == null) return;
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    fetchSeatForBooking(booking, session, response.body().get(0));
                } else {
                    finishLoadingTicket();
                }
            }

            @Override
            public void onFailure(Call<List<Play>> call, Throwable t) {
                if (!isAdded() || getView() == null) return;
                finishLoadingTicket();
            }
        });
    }

    private void fetchSeatForBooking(Booking booking, Session session, Play play) {
        Call<List<Seat>> call = api.getSeatById(SupabaseClient.getAnonKey(), "eq." + booking.getSeatId());
        call.enqueue(new Callback<List<Seat>>() {
            @Override
            public void onResponse(Call<List<Seat>> call, Response<List<Seat>> response) {
                if (!isAdded() || getView() == null) return;
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    Seat seat = response.body().get(0);
                     tickets.add(new Ticket(
                             booking.getId(),
                             play.getTitle(),
                             play.getGenre(),
                             session.getSessionDate(),
                             session.getSessionTime(),
                             seat.getRowNum(),
                             seat.getSeatNum(),
                             booking.getPriceAtBooking(),
                             getStatusText(booking.getStatusId()),
                             booking.getBookingDate(),
                             booking.getTicketToken()
                     ));
                    sortTicketsByNewest();
                     adapter.notifyDataSetChanged();
                }
                finishLoadingTicket();
            }

            @Override
            public void onFailure(Call<List<Seat>> call, Throwable t) {
                if (!isAdded() || getView() == null) return;
                finishLoadingTicket();
            }
        });
    }

    private void finishLoadingTicket() {
        pendingTicketRequests--;
        if (pendingTicketRequests > 0) return;

        sortTicketsByNewest();
        adapter.notifyDataSetChanged();
        progressBar.setVisibility(View.GONE);
        if (tickets.isEmpty()) {
            showEmptyState("У вас пока нет билетов");
        } else {
            hideEmptyState();
        }
    }

    private void sortTicketsByNewest() {
        Collections.sort(tickets, (first, second) -> compareDatesDesc(first.getBookingDate(), second.getBookingDate()));
    }

    private int compareDatesDesc(String firstDate, String secondDate) {
        if (firstDate == null && secondDate == null) {
            return 0;
        }
        if (firstDate == null) {
            return 1;
        }
        if (secondDate == null) {
            return -1;
        }
        return secondDate.compareTo(firstDate);
    }

    private void showEmptyState(String message) {
        emptyState.setText(message);
        emptyState.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
    }

    private void hideEmptyState() {
        emptyState.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);
    }

    private String getStatusText(long statusId) {
        switch ((int) statusId) {
            case 1: return "Ожидает";
            case 2: return "Подтвержден";
            case 3: return "Отменен";
            default: return "Неизвестно";
        }
    }
}
