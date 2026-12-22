package com.example.teatr.models;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Play {
    @SerializedName("id")
    private long id;

    @SerializedName("title")
    private String title;

    @SerializedName("description")
    private String description;

    @SerializedName("genre")
    private String genre;

    @SerializedName("duration_min")
    private int durationMin;

    @SerializedName("age_restriction")
    private String ageRestriction;

    @SerializedName("director")
    private String director;

    @SerializedName("theater_id")
    private long theaterId;

    @SerializedName("theaters")
    private Theater theater;

    @SerializedName("reviews")
    private List<Review> reviews;

    @SerializedName("theater_name")
    private String theaterName;

    @SerializedName("nearest_session_date")
    private String nearestSessionDate;

    @SerializedName("nearest_session_time")
    private String nearestSessionTime;

    // Геттеры
    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getGenre() { return genre; }
    public int getDurationMin() { return durationMin; }
    public String getAgeRestriction() { return ageRestriction; }
    public String getDirector() { return director; }
    public long getTheaterId() { return theaterId; }
    public Theater getTheater() { return theater; }
    public List<Review> getReviews() { return reviews; }
    public String getTheaterName() {
        if (theater != null && theater.getName() != null && !theater.getName().trim().isEmpty()) {
            return theater.getName();
        }
        return theaterName;
    }
    public String getNearestSessionDate() { return nearestSessionDate; }
    public String getNearestSessionTime() { return nearestSessionTime; }
    public double getAverageRating() {
        if (reviews == null || reviews.isEmpty()) return 0;

        double sum = 0;
        int count = 0;
        for (Review review : reviews) {
            if (review.getRating() > 0) {
                sum += review.getRating();
                count++;
            }
        }
        return count == 0 ? 0 : sum / count;
    }
    public int getRatingCount() {
        if (reviews == null) return 0;

        int count = 0;
        for (Review review : reviews) {
            if (review.getRating() > 0) count++;
        }
        return count;
    }

    // Сеттеры (если нужны)
    public void setId(long id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setDurationMin(int durationMin) { this.durationMin = durationMin; }
    public void setAgeRestriction(String ageRestriction) { this.ageRestriction = ageRestriction; }
    public void setDirector(String director) { this.director = director; }
    public void setTheaterId(long theaterId) { this.theaterId = theaterId; }
    public void setTheater(Theater theater) { this.theater = theater; }
    public void setReviews(List<Review> reviews) { this.reviews = reviews; }
    public void setTheaterName(String theaterName) { this.theaterName = theaterName; }
    public void setNearestSessionDate(String nearestSessionDate) { this.nearestSessionDate = nearestSessionDate; }
    public void setNearestSessionTime(String nearestSessionTime) { this.nearestSessionTime = nearestSessionTime; }
}
