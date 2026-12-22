package com.example.teatr.models;

import com.google.gson.annotations.SerializedName;

public class Hall {
    @SerializedName("id")
    private long id;

    @SerializedName("name")
    private String name;

    @SerializedName("theater_id")
    private long theaterId;

    @SerializedName("theaters")
    private Theater theater;

    public long getId() { return id; }
    public String getName() { return name; }
    public long getTheaterId() { return theaterId; }
    public Theater getTheater() { return theater; }

    public void setId(long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setTheaterId(long theaterId) { this.theaterId = theaterId; }
    public void setTheater(Theater theater) { this.theater = theater; }
}
