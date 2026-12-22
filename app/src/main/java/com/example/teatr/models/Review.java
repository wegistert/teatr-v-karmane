package com.example.teatr.models;

import com.google.gson.annotations.SerializedName;

public class Review {
    private transient long id;

    @SerializedName("user_id")
    private String userId;

    @SerializedName("play_id")
    private long playId;

    @SerializedName("rating")
    private int rating;

    @SerializedName("comment")
    private String comment;

    @SerializedName("created_at")
    private String createdAt;

    public Review() {
    }

    public Review(String userId, long playId, int rating, String comment) {
        this.userId = userId;
        this.playId = playId;
        this.rating = rating;
        this.comment = comment;
    }

    public long getId() { return id; }
    public String getUserId() { return userId; }
    public long getPlayId() { return playId; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public String getCreatedAt() { return createdAt; }

    public void setId(long id) { this.id = id; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setPlayId(long playId) { this.playId = playId; }
    public void setRating(int rating) { this.rating = rating; }
    public void setComment(String comment) { this.comment = comment; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
