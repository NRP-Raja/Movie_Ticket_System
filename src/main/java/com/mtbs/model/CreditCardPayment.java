package com.mtbs.model;

public class CreditCardPayment extends Payment {
    private static final long serialVersionUID = 1L;
    private String cardNumber;

    public CreditCardPayment(double amount, String cardNumber) {
        super(amount);
        this.cardNumber = cardNumber;
    }

    @Override
    public String getPaymentMethod() {
        return "Credit Card (..." + cardNumber.substring(Math.max(0, cardNumber.length() - 4)) + ")";
    }

    public String getCardNumber() {
        return cardNumber;
    }
}
