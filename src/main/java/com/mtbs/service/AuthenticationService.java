package com.mtbs.service;

import com.mtbs.dao.UserDAO;
import com.mtbs.exception.MTBSException;
import com.mtbs.model.User;

public class AuthenticationService {
    private static AuthenticationService instance;
    private UserDAO userDAO;
    private User currentUser;

    private AuthenticationService() throws MTBSException {
        this.userDAO = new UserDAO();
    }

    public static AuthenticationService getInstance() throws MTBSException {
        if (instance == null) {
            instance = new AuthenticationService();
        }
        return instance;
    }

    public User login(String username, String password) throws MTBSException {
        User user = userDAO.findByUsername(username);

        if (user == null) {
            throw new MTBSException("User not found");
        }

        if (!user.isActive()) {
            throw new MTBSException("User account is disabled");
        }

        if (!user.getPassword().equals(password)) {
            throw new MTBSException("Incorrect password");
        }

        currentUser = user;
        return user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void logout() {
        currentUser = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}
