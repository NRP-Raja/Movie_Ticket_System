package com.mtbs.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Booking implements Persistable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String showtimeId;
    private String customerName;
    private int numberOfSeats;
    private Payment payment;
    private List<Ticket> tickets;
    private List<String> snacks; // Storing snack details as strings for simplicity in this version

    public Booking(String showtimeId, String customerName, int numberOfSeats, Payment payment) {
        this.id = UUID.randomUUID().toString().substring(0, 10).toUpperCase();
        this.showtimeId = showtimeId;
        this.customerName = customerName;
        this.numberOfSeats = numberOfSeats;
        this.payment = payment;
        this.tickets = new ArrayList<>();
        this.snacks = new ArrayList<>();
    }

    @Override
    public String getId() {
        return id;
    }

    public void addTicket(Ticket ticket) {
        tickets.add(ticket);
    }

    public void addSnack(String snackDetail) {
        snacks.add(snackDetail);
    }

    public List<String> getSnacks() {
        return snacks;
    }

    // Getters
    public String getShowtimeId() {
        return showtimeId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public int getNumberOfSeats() {
        return numberOfSeats;
    }

    public Payment getPayment() {
        return payment;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }
}
