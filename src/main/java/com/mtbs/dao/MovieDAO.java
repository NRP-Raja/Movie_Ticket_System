package com.mtbs.dao;

import com.mtbs.model.Movie;

public class MovieDAO extends FileGenericDAO<Movie> {
    public MovieDAO() {
        super("movies.dat");
    }
}
