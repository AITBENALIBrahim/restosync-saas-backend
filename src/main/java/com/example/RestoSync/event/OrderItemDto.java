package com.example.RestoSync.event;

public record OrderItemDto(
        Long productId,
        String productName,
        int quantity
) {
}
