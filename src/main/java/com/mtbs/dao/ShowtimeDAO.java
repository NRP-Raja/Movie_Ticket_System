package com.mtbs.dao;

import com.mtbs.model.Showtime;

public class ShowtimeDAO extends FileGenericDAO<Showtime> {
    public ShowtimeDAO() {
        super("showtimes.dat");
    }
}
