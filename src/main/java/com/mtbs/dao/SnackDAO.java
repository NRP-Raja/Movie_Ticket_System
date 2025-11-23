package com.mtbs.dao;

import com.mtbs.exception.MTBSException;
import com.mtbs.model.Snack;

public class SnackDAO extends FileGenericDAO<Snack> {

    public SnackDAO() throws MTBSException {
        super("snacks.dat");
        initializeDefaultSnacks();
    }

    private void initializeDefaultSnacks() throws MTBSException {
        if (findAll().isEmpty()) {
            create(new Snack("Popcorn (Large)", 8.50, 100, "Food"));
            create(new Snack("Popcorn (Medium)", 6.50, 100, "Food"));
            create(new Snack("Soda (Large)", 4.50, 200, "Drink"));
            create(new Snack("Soda (Medium)", 3.50, 200, "Drink"));
            create(new Snack("Nachos", 7.00, 50, "Food"));
            create(new Snack("Candy Bar", 2.50, 150, "Food"));
        }
    }
}
