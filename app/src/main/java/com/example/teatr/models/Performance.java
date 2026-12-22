package com.example.teatr.models;

public class Performance {
    private String title;
    private String author;
    private String genre;
    private String ageRestriction;
    private String duration;
    private String description;

    public Performance(String title, String author, String genre,
                       String ageRestriction, String duration, String description) {
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.ageRestriction = ageRestriction;
        this.duration = duration;
        this.description = description;
    }

    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getGenre() { return genre; }
    public String getAgeRestriction() { return ageRestriction; }
    public String getDuration() { return duration; }
    public String getDescription() { return description; }
}
