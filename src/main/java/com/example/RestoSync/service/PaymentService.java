package com.example.RestoSync.service;

import com.example.RestoSync.dto.PaymentRequest;
import com.example.RestoSync.event.OrderItemDto;
import com.example.RestoSync.event.OrderPaidEvent;
import com.example.RestoSync.model.Payment;
import com.example.RestoSync.model.PosOrder;
import com.example.RestoSync.multitenancy.TenantContext;
import com.example.RestoSync.repository.PaymentRepository;
import com.example.RestoSync.repository.PosOrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final PosOrderRepository posOrderRepository;
    private final ApplicationEventPublisher eventPublisher;


    public PaymentService(PaymentRepository paymentRepository, PosOrderRepository posOrderRepository, ApplicationEventPublisher eventPublisher) {
        this.paymentRepository = paymentRepository;
        this.posOrderRepository = posOrderRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Payment processPayment(PaymentRequest request) {
        String currentBranch = TenantContext.getCurrentBranch();

        PosOrder posOrder = posOrderRepository.findById(request.orderId())
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + request.orderId()));

        // 1. Branch isolation security check
        if (!posOrder.getBranchCode().equals(currentBranch)) {
            throw new SecurityException("You are not authorized to process payment for an order belonging to another branch!");
        }

        // 2. Prevent duplicate payment for the same order
        if ("PAID".equalsIgnoreCase(posOrder.getStatus())) {
            throw new IllegalStateException("This order has already been paid!");
        }

        // 3. Validate the payment amount
        if (request.amount() < posOrder.getTotalAmount()) {
            throw new IllegalArgumentException("The paid amount (" + request.amount() +
                    ") is less than the total invoice amount (" + posOrder.getTotalAmount() + ")!");
        }

        // 4. Create and save the payment record
        Payment payment = new Payment();
        payment.setOrderId(posOrder.getId());
        payment.setAmountPaid(posOrder.getTotalAmount()); // Record the actual invoice total as revenue
        payment.setPaymentMethod(request.paymentMethod().toUpperCase());
        payment.setStatus("SUCCESS");
        payment.setPaymentDate(LocalDateTime.now());
        payment.setBranchCode(currentBranch);

        String uniqueRef = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        payment.setTransactionReference(uniqueRef);

        Payment savedPayment = paymentRepository.save(payment);

        // 5. Update the order status to 'PAID'
        posOrder.setStatus("PAID");
        posOrderRepository.save(posOrder); // 6. Convert order items and trigger a payment event to automatically deduct inventory in the background
        List<OrderItemDto> soldItems = posOrder.getItems().stream()
                .map(item -> new OrderItemDto(
                        item.getProductId(),
                        item.getProductName(),
                        item.getQuantity()
                ))
                .toList();

        eventPublisher.publishEvent(new OrderPaidEvent(posOrder.getId(), currentBranch, soldItems));

        System.out.println("[Payment - " + currentBranch + "] Payment successful for order #" + posOrder.getId() +
                " | Reference: " + uniqueRef + " | Change due to customer: " +
                Math.round((request.amount() - posOrder.getTotalAmount()) * 100.0) / 100.0 + " AED");

        return savedPayment;
    }

    public List<Payment> getBranchPayments() {
        return paymentRepository.findByBranchCodeOrderByPaymentDateDesc(TenantContext.getCurrentBranch());
    }

    public Payment getPaymentByReference(String reference) {
        return paymentRepository.findByTransactionReference(reference)
                .orElseThrow(() -> new RuntimeException("Invoice not found with reference: " + reference));
    }
}
