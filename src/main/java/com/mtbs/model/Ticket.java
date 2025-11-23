package com.mtbs.model;

import java.io.Serializable;
import java.util.UUID;

public class Ticket implements Serializable {
    private static final long serialVersionUID = 1L;

    private String ticketId;
    private String bookingId;
    private String movieTitle;
    private String showtimeInfo;
    private String seatNumber;
    private double price;
    private String customerName;

    public Ticket(String bookingId, String movieTitle, String showtimeInfo, String seatNumber, double price,
            String customerName) {
        this.ticketId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.bookingId = bookingId;
        this.movieTitle = movieTitle;
        this.showtimeInfo = showtimeInfo;
        this.seatNumber = seatNumber;
        this.price = price;
        this.customerName = customerName;
    }

    public String getQrData() {
        return "ID:" + ticketId + "|MOV:" + movieTitle + "|TIME:" + showtimeInfo + "|SEAT:" + seatNumber;
    }

    // Getters
    public String getTicketId() {
        return ticketId;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public String getShowtimeInfo() {
        return showtimeInfo;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public double getPrice() {
        return price;
    }

    public String getCustomerName() {
        return customerName;
    }
}
