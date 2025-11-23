package com.mtbs.model;

import java.util.UUID;

/**
 * Represents a Movie entity.
 */
public class Movie implements Persistable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String title;
    private String genre;
    private int duration; // in minutes
    private String rating; // e.g., PG-13
    private double price;

    public Movie(String title, String genre, int duration, String rating, double price) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.genre = genre;
        this.duration = duration;
        this.rating = rating;
        this.price = price;
    }

    @Override
    public String getId() {
        return id;
    }

    // Getters and Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public String getRating() { return rating; }
    public void setRating(String rating) { this.rating = rating; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    @Override
    public String toString() {
        return title + " (" + rating + ")";
    }
}
