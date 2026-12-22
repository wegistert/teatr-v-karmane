package com.example.teatr.demo;

public final class DemoTicket {
    private DemoTicket() {}

    public static String payload(long bookingId) {
        if (bookingId <= 0) throw new IllegalArgumentException("Expected a booking id");
        return "TEATR-DEMO-" + bookingId;
    }
}
