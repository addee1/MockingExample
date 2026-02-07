package com.example.payment;

public interface PaymentGateway {
    PaymentResponse charge(double amount);
}
