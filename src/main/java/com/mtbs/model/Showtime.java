package com.mtbs.model;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Represents a Showtime for a specific movie.
 */
public class Showtime implements Persistable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String movieId;
    private LocalDate date;
    private String time; // e.g., "18:30"
    private int totalSeats;
    private int bookedSeats;

    public Showtime(String movieId, LocalDate date, String time, int totalSeats) {
        this.id = UUID.randomUUID().toString();
        this.movieId = movieId;
        this.date = date;
        this.time = time;
        this.totalSeats = totalSeats;
        this.bookedSeats = 0;
    }

    @Override
    public String getId() {
        return id;
    }

    public int getAvailableSeats() {
        return totalSeats - bookedSeats;
    }

    public void bookSeats(int count) {
        if (count <= getAvailableSeats()) {
            this.bookedSeats += count;
        } else {
            throw new IllegalStateException("Not enough seats available.");
        }
    }

    // Getters and Setters
    public String getMovieId() {
        return movieId;
    }

    public void setMovieId(String movieId) {
        this.movieId = movieId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }

    public int getBookedSeats() {
        return bookedSeats;
    }

    @Override
    public String toString() {
        return date + " " + time + " (" + getAvailableSeats() + " seats left)";
    }
}
