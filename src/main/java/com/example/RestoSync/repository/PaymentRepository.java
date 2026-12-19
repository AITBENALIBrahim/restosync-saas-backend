package com.example.RestoSync.repository;

import com.example.RestoSync.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByTransactionReference(String transactionReference);

    List<Payment> findByBranchCodeOrderByPaymentDateDesc(String branchCode);

    @Query("SELECT COALESCE(SUM(p.amountPaid), 0.0) FROM Payment p " +
            "WHERE p.branchCode = :branchCode AND p.status = 'SUCCESS' " +
            "AND p.paymentDate BETWEEN :startDate AND :endDate")
    double calculateTotalRevenueByBranchAndDate(
            @Param("branchCode") String branchCode,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(p) FROM Payment p " +
            "WHERE p.branchCode = :branchCode AND p.status = 'SUCCESS' " +
            "AND p.paymentDate BETWEEN :startDate AND :endDate")
    long countSuccessfulPaymentsByBranchAndDate(
            @Param("branchCode") String branchCode,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COALESCE(SUM(p.amountPaid), 0.0) FROM Payment p " +
            "WHERE p.branchCode = :branchCode AND p.status = 'SUCCESS' " +
            "AND p.paymentMethod = :method " +
            "AND p.paymentDate BETWEEN :startDate AND :endDate")
    double calculateRevenueByMethod(
            @Param("branchCode") String branchCode,
            @Param("method") String method,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}
