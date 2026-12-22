package com.example.teatr.models;

public class BookingModel {
    private String performanceTitle;
    private String date;
    private String time;
    private String hallName;
    private String selectedSeats;
    private double totalPrice;

    public BookingModel() {
    }

    public BookingModel(String performanceTitle, String date, String time,
                        String hallName, String selectedSeats, double totalPrice) {
        this.performanceTitle = performanceTitle;
        this.date = date;
        this.time = time;
        this.hallName = hallName;
        this.selectedSeats = selectedSeats;
        this.totalPrice = totalPrice;
    }

    public String getPerformanceTitle() {
        return performanceTitle;
    }

    public void setPerformanceTitle(String performanceTitle) {
        this.performanceTitle = performanceTitle;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getHallName() {
        return hallName;
    }

    public void setHallName(String hallName) {
        this.hallName = hallName;
    }

    public String getSelectedSeats() {
        return selectedSeats;
    }

    public void setSelectedSeats(String selectedSeats) {
        this.selectedSeats = selectedSeats;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }
}
