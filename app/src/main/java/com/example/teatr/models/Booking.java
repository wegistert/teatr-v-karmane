package com.example.teatr.models;

import com.google.gson.annotations.SerializedName;

public class Booking {
    private Long id;

    @SerializedName("user_id")
    private String userId;

    @SerializedName("session_id")
    private long sessionId;

    @SerializedName("seat_id")
    private long seatId;

    @SerializedName("status_id")
    private long statusId;

    @SerializedName("booking_date")
    private String bookingDate;

    @SerializedName("price_at_booking")
    private double priceAtBooking;

    @SerializedName("ticket_token")
    private String ticketToken;

    // Геттеры
    public long getId() { return id == null ? 0 : id; }

    public String getUserId() { return userId; }
    public long getSessionId() { return sessionId; }
    public long getSeatId() { return seatId; }
    public long getStatusId() { return statusId; }
    public String getBookingDate() { return bookingDate; }
    public double getPriceAtBooking() { return priceAtBooking; }
    public String getTicketToken() { return ticketToken; }

    // Сеттеры
    public void setId(long id) { this.id = id; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setSessionId(long sessionId) { this.sessionId = sessionId; }
    public void setSeatId(long seatId) { this.seatId = seatId; }
    public void setStatusId(long statusId) { this.statusId = statusId; }
    public void setBookingDate(String bookingDate) { this.bookingDate = bookingDate; }
    public void setPriceAtBooking(double priceAtBooking) { this.priceAtBooking = priceAtBooking; }
    public void setTicketToken(String ticketToken) { this.ticketToken = ticketToken; }
}
