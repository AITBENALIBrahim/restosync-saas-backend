package com.example.RestoSync.dto;

public record OrderItemRequest(
        Long productId,
        int quantity,
        String specialInstructions
) {}