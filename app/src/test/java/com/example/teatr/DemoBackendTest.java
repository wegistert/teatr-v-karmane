package com.example.teatr;

import com.example.teatr.api.SupabaseApi;
import com.example.teatr.demo.DemoBackend;
import com.example.teatr.demo.DemoTicket;
import com.example.teatr.models.Booking;
import com.example.teatr.models.Play;
import com.example.teatr.models.Session;

import org.junit.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import static org.junit.Assert.*;

public class DemoBackendTest {
    private final SupabaseApi api = new Retrofit.Builder().baseUrl("https://demo.invalid/")
            .client(new OkHttpClient.Builder().addInterceptor(new DemoBackend()).build())
            .addConverterFactory(GsonConverterFactory.create()).build().create(SupabaseApi.class);

    @Test
    public void catalogHasSessionsAndSeats() throws IOException {
        List<Play> plays = api.getPlays("demo", "*").execute().body();
        assertEquals(6, plays.size());
        for (Play play : plays) {
            List<Session> sessions = api.getSessionsByPlay("demo", "eq." + play.getId()).execute().body();
            assertEquals(3, sessions.size());
            assertTrue(sessions.get(0).getSessionDate().compareTo(sessions.get(1).getSessionDate()) < 0);
            String hall = "eq." + sessions.get(0).getHallId();
            assertEquals(60, api.getSeatsByHall("demo", hall, "row_num,seat_num").execute().body().size());
        }
    }

    private Booking seat(long seatId) {
        Booking booking = new Booking();
        booking.setUserId("guest");
        booking.setSeatId(seatId);
        booking.setSessionId(10);
        return booking;
    }

    private List<Booking> tickets() throws IOException {
        return api.getUserBookings("demo", "Bearer demo", "eq.guest", "*").execute().body();
    }

    @Test
    public void twoSeatsProduceDistinctQrPayloads() throws IOException {
        assertTrue(api.createBookings("demo", "Bearer demo", Arrays.asList(seat(101), seat(104)))
                .execute().isSuccessful());
        List<Booking> bookings = tickets();
        assertEquals(2, bookings.size());
        assertEquals(2, bookings.get(0).getStatusId());
        assertNotEquals(DemoTicket.payload(bookings.get(0).getId()),
                DemoTicket.payload(bookings.get(1).getId()));
    }

    @Test
    public void conflictRejectsEntireOrder() throws IOException {
        assertEquals(409, api.createBookings("demo", "Bearer demo", Arrays.asList(seat(101), seat(102)))
                .execute().code());
        assertTrue(tickets().isEmpty());
        assertTrue(api.createBookings("demo", "Bearer demo", Collections.singletonList(seat(101)))
                .execute().isSuccessful());
        assertEquals(409, api.createBookings("demo", "Bearer demo", Collections.singletonList(seat(101)))
                .execute().code());
        assertEquals(1, tickets().size());
    }

    @Test
    public void favoritesAreScopedToTheSelectedPlay() throws IOException {
        assertTrue(api.addFavorite("demo", "Bearer demo",
                java.util.Map.of("user_id", "guest", "play_id", 1)).execute().isSuccessful());
        assertEquals(1, api.isFavorite("demo", "Bearer demo", "eq.guest", "eq.1").execute().body().size());
        assertTrue(api.isFavorite("demo", "Bearer demo", "eq.guest", "eq.2").execute().body().isEmpty());
        assertTrue(api.removeFavorite("demo", "Bearer demo", "eq.guest", "eq.1").execute().isSuccessful());
        assertTrue(api.getFavorites("demo", "Bearer demo", "eq.guest").execute().body().isEmpty());
    }
}
