package com.example.RestoSync.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pos_orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PosOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String orderType; // DINE_IN, TAKEAWAY, DELIVERY

    private Integer tableNumber;

    @Column(nullable = false)
    private double totalAmount;

    @Column(nullable = false)
    private String status; // PENDING, PREPARING, READY, PAID, CANCELLED

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private String branchCode;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "pos_order_items", joinColumns = @JoinColumn(name = "order_id"))
    private List<OrderItem> items = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItem {
        private Long productId;
        private String productName;
        private int quantity;
        private double price;
        private String specialInstructions;
    }
}