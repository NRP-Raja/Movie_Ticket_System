package com.mtbs.model;

import java.io.Serializable;

/**
 * Abstract Payment class.
 */
public abstract class Payment implements Serializable {
    private static final long serialVersionUID = 1L;
    protected double amount;

    public Payment(double amount) {
        this.amount = amount;
    }

    public double getAmount() {
        return amount;
    }

    public abstract String getPaymentMethod();
}
