package com.example.RestoSync.dto;

public record RevenueSummaryDTO(
        String branchCode,
        double totalRevenue,
        long totalCompletedOrders,
        double averageOrderValue,
        double cashRevenue,
        double cardRevenue
) {
}
