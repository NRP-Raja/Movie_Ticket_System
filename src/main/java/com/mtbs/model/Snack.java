package com.mtbs.model;

import java.util.UUID;

public class Snack implements Persistable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private double price;
    private int stockQuantity;
    private String type; // e.g., "Food", "Drink"

    public Snack(String name, double price, int stockQuantity, String type) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.type = type;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return name + " ($" + String.format("%.2f", price) + ")";
    }
}
