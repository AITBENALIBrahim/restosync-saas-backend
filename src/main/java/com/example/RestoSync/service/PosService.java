package com.example.RestoSync.service;

import com.example.RestoSync.dto.OrderItemRequest;
import com.example.RestoSync.dto.OrderRequest;
import com.example.RestoSync.event.OrderCreatedEvent;
import com.example.RestoSync.model.PosOrder;
import com.example.RestoSync.model.Product;
import com.example.RestoSync.multitenancy.TenantContext;
import com.example.RestoSync.repository.PosOrderRepository;
import com.example.RestoSync.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PosService {
    private final ProductRepository productRepository;
    private final PosOrderRepository orderRepository;
    private final ApplicationEventPublisher eventPublisher;

    public PosService(ProductRepository productRepository,
                      PosOrderRepository orderRepository,
                      ApplicationEventPublisher eventPublisher) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public PosOrder createOrder(OrderRequest request) {
        if (request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException("Cannot create an empty order; items are required!");
        }

        if ("DINE_IN".equalsIgnoreCase(request.orderType()) && request.tableNumber() == null) {
            throw new IllegalArgumentException("A table number must be specified for 'DINE_IN' orders!");
        }

        String currentBranch = TenantContext.getCurrentBranch();
        double calculatedTotal = 0.0;
        List<PosOrder.OrderItem> orderItems = new ArrayList<>();

        for (OrderItemRequest itemReq : request.items()) {
            if (itemReq.quantity() <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than zero!");
            }

            Product product = productRepository.findById(itemReq.productId())
                    .orElseThrow(() -> new RuntimeException("Product not found with ID: " + itemReq.productId()));

            double itemTotal = product.getPrice() * itemReq.quantity();
            calculatedTotal += itemTotal;

            orderItems.add(new PosOrder.OrderItem(
                    product.getId(),
                    product.getName(),
                    itemReq.quantity(),
                    product.getPrice(),
                    itemReq.specialInstructions()
            ));
        }

        PosOrder newOrder = new PosOrder();
        newOrder.setOrderType(request.orderType().toUpperCase());
        newOrder.setTableNumber(request.tableNumber());
        newOrder.setTotalAmount(Math.round(calculatedTotal * 100.0) / 100.0);
        newOrder.setStatus("PENDING");
        newOrder.setBranchCode(currentBranch);
        newOrder.setItems(orderItems);

        PosOrder savedOrder = orderRepository.save(newOrder);
        System.out.println("[POS - " + currentBranch + "] Order #" + savedOrder.getId() + " created | Total: " + savedOrder.getTotalAmount() + " AED");

        // Trigger an order-created event to notify the Kitchen Display System (KDS) in real-time
        eventPublisher.publishEvent(new OrderCreatedEvent(savedOrder));

        return savedOrder;
    }

    public List<PosOrder> getCurrentBranchOrders() {
        String currentBranch = TenantContext.getCurrentBranch();
        return orderRepository.findByBranchCodeOrderByCreatedAtDesc(currentBranch);
    }

    public List<PosOrder> getActiveOrdersForBranch() {
        String currentBranch = TenantContext.getCurrentBranch();
        return orderRepository.findByBranchCodeAndStatusIn(currentBranch, List.of("PENDING", "PREPARING", "READY"));
    }

    @Transactional
    public PosOrder updateOrderStatus(Long orderId, String newStatus) {
        String currentBranch = TenantContext.getCurrentBranch();
        PosOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found!"));

        // Multi-branch protection: prevent one branch from modifying an order belonging to another branch
        if (!order.getBranchCode().equals(currentBranch)) {
            throw new SecurityException("You are not authorized to modify an order belonging to another branch!");
        }

        order.setStatus(newStatus.toUpperCase());
        return orderRepository.save(order);
    }
}
