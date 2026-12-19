package com.example.RestoSync.service;

import com.example.RestoSync.dto.RevenueSummaryDTO;
import com.example.RestoSync.dto.TopProductDTO;
import com.example.RestoSync.multitenancy.TenantContext;
import com.example.RestoSync.repository.PaymentRepository;
import com.example.RestoSync.repository.PosOrderRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class AnalyticsService {
    private final PaymentRepository paymentRepository;
    private final PosOrderRepository posOrderRepository;

    public AnalyticsService(PaymentRepository paymentRepository, PosOrderRepository posOrderRepository) {
        this.paymentRepository = paymentRepository;
        this.posOrderRepository = posOrderRepository;
    }

    public RevenueSummaryDTO getRevenueReport(LocalDate startDate, LocalDate endDate) {
        String currentBranch = TenantContext.getCurrentBranch();

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        double totalRevenue = paymentRepository.calculateTotalRevenueByBranchAndDate(currentBranch, startDateTime, endDateTime);
        long totalOrders = paymentRepository.countSuccessfulPaymentsByBranchAndDate(currentBranch, startDateTime, endDateTime);
        double cashRevenue = paymentRepository.calculateRevenueByMethod(currentBranch, "CASH", startDateTime, endDateTime);
        double cardRevenue = paymentRepository.calculateRevenueByMethod(currentBranch, "CARD", startDateTime, endDateTime);

        double averageOrderValue = (totalOrders > 0) ? (totalRevenue / totalOrders) : 0.0;
        averageOrderValue = Math.round(averageOrderValue * 100.0) / 100.0;

        System.out.println("📊 [Analytics] Revenue report generated for branch: " + currentBranch +
                " | Total: " + totalRevenue + " AED");

        return new RevenueSummaryDTO(
                currentBranch,
                totalRevenue,
                totalOrders,
                averageOrderValue,
                cashRevenue,
                cardRevenue
        );
    }

    public List<TopProductDTO> getTopSellingProducts(int limit) {
        String currentBranch = TenantContext.getCurrentBranch();
        return posOrderRepository.findTopSellingProductsByBranch(currentBranch, PageRequest.of(0, limit));
    }
}
