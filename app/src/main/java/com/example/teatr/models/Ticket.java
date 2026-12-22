package com.example.teatr.models;

public class Ticket {
    private long bookingId;
    private String playTitle;
    private String playGenre;
    private String sessionDate;
    private String sessionTime;
    private int rowNum;
    private int seatNum;
    private double price;
    private String status;
    private String bookingDate;
    private String ticketToken;

    public Ticket(long bookingId, String playTitle, String playGenre,
                  String sessionDate, String sessionTime,
                  int rowNum, int seatNum, double price, String status, String bookingDate, String ticketToken) {
        this.bookingId = bookingId;
        this.playTitle = playTitle;
        this.playGenre = playGenre;
        this.sessionDate = sessionDate;
        this.sessionTime = sessionTime;
        this.rowNum = rowNum;
        this.seatNum = seatNum;
        this.price = price;
        this.status = status;
        this.bookingDate = bookingDate;
        this.ticketToken = ticketToken;
    }

    // Геттеры
    public long getBookingId() { return bookingId; }
    public String getPlayTitle() { return playTitle; }
    public String getPlayGenre() { return playGenre; }
    public String getSessionDate() { return sessionDate; }
    public String getSessionTime() { return sessionTime; }
    public int getRowNum() { return rowNum; }
    public int getSeatNum() { return seatNum; }
    public double getPrice() { return price; }
    public String getStatus() { return status; }
    public String getBookingDate() { return bookingDate; }
    public String getTicketToken() { return ticketToken; }
    public boolean isConfirmed() { return "Подтвержден".equals(status); }
}
