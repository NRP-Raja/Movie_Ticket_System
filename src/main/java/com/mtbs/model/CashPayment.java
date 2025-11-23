package com.mtbs.model;

public class CashPayment extends Payment {
    private static final long serialVersionUID = 1L;

    public CashPayment(double amount) {
        super(amount);
    }

    @Override
    public String getPaymentMethod() {
        return "Cash";
    }
}
