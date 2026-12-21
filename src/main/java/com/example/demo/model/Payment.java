package com.example.demo.model;

import java.math.BigDecimal;

public class Payment {
    private BigDecimal amount;

    protected Payment() {}

    public Payment(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive.");
        }
        this.amount = amount;
    }

    public BigDecimal getAmount() { return amount; }
}
