package com.example.teatr.models;

import com.google.gson.annotations.SerializedName;

public class Seat {
    @SerializedName("id")
    private long id;

    @SerializedName("hall_id")
    private long hallId;

    @SerializedName("row_num")
    private int rowNum;

    @SerializedName("seat_num")
    private int seatNum;

    // Вспомогательное поле для UI (не хранится в БД)
    private boolean bookedForThisSession;

    // Геттеры
    public long getId() { return id; }
    public long getHallId() { return hallId; }
    public int getRowNum() { return rowNum; }
    public int getSeatNum() { return seatNum; }
    public boolean isBookedForThisSession() { return bookedForThisSession; }

    // Сеттеры
    public void setId(long id) { this.id = id; }
    public void setHallId(long hallId) { this.hallId = hallId; }
    public void setRowNum(int rowNum) { this.rowNum = rowNum; }
    public void setSeatNum(int seatNum) { this.seatNum = seatNum; }
    public void setBookedForThisSession(boolean booked) { this.bookedForThisSession = booked; }
}
