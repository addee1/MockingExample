package com.example.payment;

public class PaymentProcessor {


    private final PaymentGateway paymentGateway;
    private final PaymentRepository paymentRepository;
    private final EmailSender emailSender;

    public PaymentProcessor(PaymentGateway paymentGateway, PaymentRepository paymentRepository, EmailSender emailSender) {
        this.paymentGateway = paymentGateway;
        this.paymentRepository = paymentRepository;
        this.emailSender = emailSender;
    }

    public boolean processPayment(double amount) {
        PaymentResponse response = paymentGateway.charge(amount);

        if (response.isSuccess()) {
            paymentRepository.savePayment(amount, "SUCCESS");
            emailSender.sendPaymentConfirmation("adam@domain.com", amount);
            return true;
        }

        return false;
    }
}
