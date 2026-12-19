package com.example.RestoSync.dto;

public record TopProductDTO(
        String productName,
        long totalQuantitySold,
        double totalGeneratedRevenue
) {
}
