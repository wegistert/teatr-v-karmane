package com.example.teatr.models;

import com.google.gson.annotations.SerializedName;

public class Session {
    @SerializedName("id")
    private long id;

    @SerializedName("play_id")
    private long playId;

    @SerializedName("hall_id")
    private long hallId;

    @SerializedName("session_date")
    private String sessionDate;

    @SerializedName("session_time")
    private String sessionTime;

    @SerializedName("price")
    private double price;

    @SerializedName("halls")
    private Hall hall;

    // Геттеры
    public long getId() { return id; }
    public long getPlayId() { return playId; }
    public long getHallId() { return hallId; }
    public String getSessionDate() { return sessionDate; }
    public String getSessionTime() { return sessionTime; }
    public double getPrice() { return price; }
    public Hall getHall() { return hall; }

    // Сеттеры
    public void setId(long id) { this.id = id; }
    public void setPlayId(long playId) { this.playId = playId; }
    public void setHallId(long hallId) { this.hallId = hallId; }
    public void setSessionDate(String sessionDate) { this.sessionDate = sessionDate; }
    public void setSessionTime(String sessionTime) { this.sessionTime = sessionTime; }
    public void setPrice(double price) { this.price = price; }
    public void setHall(Hall hall) { this.hall = hall; }
}
