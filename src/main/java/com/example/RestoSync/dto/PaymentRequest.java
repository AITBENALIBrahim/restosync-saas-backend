package com.example.RestoSync.dto;

public record PaymentRequest(
        Long orderId,
        double amount,
        String paymentMethod
) {
}
