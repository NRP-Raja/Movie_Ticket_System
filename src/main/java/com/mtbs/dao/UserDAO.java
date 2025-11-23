package com.mtbs.dao;

import com.mtbs.exception.MTBSException;
import com.mtbs.model.Role;
import com.mtbs.model.User;

public class UserDAO extends FileGenericDAO<User> {

    public UserDAO() throws MTBSException {
        super("users.dat");
        initializeDefaultUsers();
    }

    public User findByUsername(String username) throws MTBSException {
        return findAll().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .orElse(null);
    }

    private void initializeDefaultUsers() throws MTBSException {
        if (findAll().isEmpty()) {
            // Admin: Raja / Raja1020
            User admin = new User("Raja", "Raja1020", "Raja (Administrator)", Role.ADMIN);
            create(admin);

            // Cashier: Roise / Roise1020
            User cashier = new User("Roise", "Roise1020", "Roise (Cashier)", Role.CASHIER);
            create(cashier);
        }
    }
}
