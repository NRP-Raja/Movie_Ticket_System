package com.mtbs.controller;

import com.mtbs.dao.BookingDAO;
import com.mtbs.dao.MovieDAO;
import com.mtbs.dao.ShowtimeDAO;
import com.mtbs.exception.MTBSException;
import com.mtbs.model.*;
import com.mtbs.util.ValidationUtil;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class MainController {
    private MovieDAO movieDAO;
    private ShowtimeDAO showtimeDAO;
    private BookingDAO bookingDAO;
    private com.mtbs.dao.SnackDAO snackDAO;

    public MainController() {
        try {
            movieDAO = new MovieDAO();
            showtimeDAO = new ShowtimeDAO();
            bookingDAO = new BookingDAO();
            snackDAO = new com.mtbs.dao.SnackDAO();
        } catch (MTBSException e) {
            e.printStackTrace();
        }
    }

    // Snack Operations
    public List<Snack> getAllSnacks() throws MTBSException {
        return snackDAO.findAll();
    }

    public void addSnack(String name, String priceStr, String stockStr, String type) throws MTBSException {
        if (ValidationUtil.isEmpty(name) || ValidationUtil.isEmpty(priceStr) || ValidationUtil.isEmpty(stockStr)) {
            throw new MTBSException("All fields are required.");
        }
        if (!ValidationUtil.isPositiveNumber(priceStr)) {
            throw new MTBSException("Price must be a positive number.");
        }
        if (!ValidationUtil.isPositiveInteger(stockStr)) {
            throw new MTBSException("Stock must be a positive integer.");
        }

        Snack snack = new Snack(name, Double.parseDouble(priceStr), Integer.parseInt(stockStr), type);
        snackDAO.create(snack);
    }

    public void updateSnack(Snack snack) throws MTBSException {
        snackDAO.update(snack);
    }

    public void deleteSnack(String id) throws MTBSException {
        snackDAO.delete(id);
    }

    // Movie Operations
    public void addMovie(String title, String genre, String durationStr, String rating, String priceStr)
            throws MTBSException {
        if (ValidationUtil.isEmpty(title) || ValidationUtil.isEmpty(genre) ||
                ValidationUtil.isEmpty(durationStr) || ValidationUtil.isEmpty(rating)
                || ValidationUtil.isEmpty(priceStr)) {
            throw new MTBSException("All fields are required.");
        }
        if (!ValidationUtil.isPositiveInteger(durationStr)) {
            throw new MTBSException("Duration must be a positive integer.");
        }
        if (!ValidationUtil.isPositiveNumber(priceStr)) {
            throw new MTBSException("Price must be a positive number.");
        }

        int duration = Integer.parseInt(durationStr);
        double price = Double.parseDouble(priceStr);

        Movie movie = new Movie(title, genre, duration, rating, price);
        movieDAO.create(movie);
    }

    public void updateMovie(Movie movie) throws MTBSException {
        movieDAO.update(movie);
    }

    public void deleteMovie(String id) throws MTBSException {
        // Cascading delete: Remove associated showtimes first
        List<Showtime> showtimes = showtimeDAO.findAll();
        for (Showtime s : showtimes) {
            if (s.getMovieId().equals(id)) {
                showtimeDAO.delete(s.getId());
            }
        }
        movieDAO.delete(id);
    }

    public List<Movie> getAllMovies() throws MTBSException {
        return movieDAO.findAll();
    }

    public List<Movie> searchMovies(String query) throws MTBSException {
        List<Movie> allMovies = movieDAO.findAll();
        if (query == null || query.trim().isEmpty()) {
            return allMovies;
        }
        String lowerQuery = query.toLowerCase();
        return allMovies.stream()
                .filter(m -> m.getTitle().toLowerCase().contains(lowerQuery) ||
                        m.getGenre().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
    }

    // Showtime Operations
    public void addShowtime(Movie movie, LocalDate date, String time, String totalSeatsStr) throws MTBSException {
        if (movie == null || date == null || ValidationUtil.isEmpty(time) || ValidationUtil.isEmpty(totalSeatsStr)) {
            throw new MTBSException("All fields are required.");
        }
        if (!ValidationUtil.isPositiveInteger(totalSeatsStr)) {
            throw new MTBSException("Total seats must be a positive integer.");
        }

        int totalSeats = Integer.parseInt(totalSeatsStr);
        Showtime showtime = new Showtime(movie.getId(), date, time, totalSeats);
        showtimeDAO.create(showtime);
    }

    public List<Showtime> getAllShowtimes() throws MTBSException {
        return showtimeDAO.findAll();
    }

    public List<Showtime> getShowtimesForMovie(String movieId) throws MTBSException {
        return showtimeDAO.findAll().stream()
                .filter(s -> s.getMovieId().equals(movieId))
                .collect(Collectors.toList());
    }

    // Booking Operations
    public Booking createBooking(Showtime showtime, String customerName, String seatsStr, String paymentMethod,
            String cardNumber, java.util.Map<Snack, Integer> selectedSnacks) throws MTBSException {
        if (showtime == null || ValidationUtil.isEmpty(customerName) || ValidationUtil.isEmpty(seatsStr)) {
            throw new MTBSException("All fields are required.");
        }
        if (!ValidationUtil.isPositiveInteger(seatsStr)) {
            throw new MTBSException("Number of seats must be a positive integer.");
        }

        int seats = Integer.parseInt(seatsStr);
        if (seats > showtime.getAvailableSeats()) {
            throw new MTBSException("Not enough seats available.");
        }

        Movie movie = movieDAO.read(showtime.getMovieId());
        if (movie == null) {
            throw new MTBSException("Movie not found.");
        }

        double totalPrice = movie.getPrice() * seats;
        
        // Calculate snack cost and check stock
        if (selectedSnacks != null) {
            for (java.util.Map.Entry<Snack, Integer> entry : selectedSnacks.entrySet()) {
                Snack snack = entry.getKey();
                int quantity = entry.getValue();
                if (quantity > 0) {
                    if (snack.getStockQuantity() < quantity) {
                        throw new MTBSException("Not enough stock for " + snack.getName());
                    }
                    totalPrice += snack.getPrice() * quantity;
                }
            }
        }

        Payment payment;
        if ("Cash".equalsIgnoreCase(paymentMethod)) {
            payment = new CashPayment(totalPrice);
        } else if ("Credit Card".equalsIgnoreCase(paymentMethod)) {
            if (ValidationUtil.isEmpty(cardNumber)) {
                throw new MTBSException("Card number is required for Credit Card payment.");
            }
            payment = new CreditCardPayment(totalPrice, cardNumber);
        } else {
            throw new MTBSException("Invalid payment method.");
        }

        Booking booking = new Booking(showtime.getId(), customerName, seats, payment);

        // Add snacks to booking and update stock
        if (selectedSnacks != null) {
            for (java.util.Map.Entry<Snack, Integer> entry : selectedSnacks.entrySet()) {
                Snack snack = entry.getKey();
                int quantity = entry.getValue();
                if (quantity > 0) {
                    booking.addSnack(quantity + "x " + snack.getName() + " ($" + String.format("%.2f", snack.getPrice() * quantity) + ")");
                    snack.setStockQuantity(snack.getStockQuantity() - quantity);
                    snackDAO.update(snack);
                }
            }
        }

        // Generate tickets
        for (int i = 0; i < seats; i++) {
            String seatNum = "S" + (showtime.getBookedSeats() + i + 1);
            Ticket ticket = new Ticket(booking.getId(), movie.getTitle(), showtime.getDate() + " " + showtime.getTime(),
                    seatNum, movie.getPrice(), customerName);
            booking.addTicket(ticket);
        }

        // Update showtime and save booking
        showtime.bookSeats(seats);
        showtimeDAO.update(showtime);
        bookingDAO.create(booking);

        return booking;
    }

    // Reporting
    public double getTotalRevenue() throws MTBSException {
        List<Booking> bookings = bookingDAO.findAll();
        return bookings.stream()
                .mapToDouble(b -> b.getPayment().getAmount())
                .sum();
    }

    public int getTotalBookingsCount() throws MTBSException {
        return bookingDAO.findAll().size();
    }

    public int getTotalTicketsSold() throws MTBSException {
        return bookingDAO.findAll().stream()
                .mapToInt(Booking::getNumberOfSeats)
                .sum();
    }
}
