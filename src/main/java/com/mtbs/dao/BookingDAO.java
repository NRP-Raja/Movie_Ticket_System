package com.mtbs.dao;

import com.mtbs.model.Booking;

public class BookingDAO extends FileGenericDAO<Booking> {
    public BookingDAO() {
        super("bookings.dat");
    }
}
