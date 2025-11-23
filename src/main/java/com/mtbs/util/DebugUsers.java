package com.mtbs.util;

import com.mtbs.dao.UserDAO;
import com.mtbs.exception.MTBSException;
import com.mtbs.model.User;

public class DebugUsers {
    public static void main(String[] args) {
        try {
            UserDAO userDAO = new UserDAO();
            System.out.println("=== All Users in Database ===");
            for (User user : userDAO.findAll()) {
                System.out.println("ID: " + user.getId());
                System.out.println("Username: '" + user.getUsername() + "'");
                System.out.println("Password: '" + user.getPassword() + "'");
                System.out.println("Full Name: " + user.getFullName());
                System.out.println("Role: " + user.getRole());
                System.out.println("Active: " + user.isActive());
                System.out.println("---");
            }
            
            System.out.println("\n=== Testing Login ===");
            System.out.println("Testing: Raja / Raja1020");
            User found = userDAO.findByUsername("Raja");
            if (found != null) {
                System.out.println("User found!");
                System.out.println("Stored password: '" + found.getPassword() + "'");
                System.out.println("Password matches: " + found.getPassword().equals("Raja1020"));
            } else {
                System.out.println("User NOT found!");
            }
            
        } catch (MTBSException e) {
            e.printStackTrace();
        }
    }
}
