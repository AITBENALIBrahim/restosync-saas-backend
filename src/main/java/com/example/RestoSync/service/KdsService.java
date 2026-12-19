package com.example.RestoSync.service;

import com.example.RestoSync.event.OrderCreatedEvent;
import com.example.RestoSync.model.PosOrder;
import com.example.RestoSync.multitenancy.TenantContext;
import com.example.RestoSync.repository.PosOrderRepository;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class KdsService {

    private final Map<String, CopyOnWriteArrayList<SseEmitter>> branchEmitters = new ConcurrentHashMap<>();
    private final PosOrderRepository orderRepository;

    public KdsService(PosOrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public SseEmitter connectKitchenDisplay() {
        String currentBranch = TenantContext.getCurrentBranch();
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);

        branchEmitters.computeIfAbsent(currentBranch, k -> new CopyOnWriteArrayList<>()).add(emitter);

        Runnable cleanup = () -> {
            CopyOnWriteArrayList<SseEmitter> list = branchEmitters.get(currentBranch);
            if (list != null) {
                list.remove(emitter);
            }
        };

        emitter.onCompletion(cleanup);
        emitter.onTimeout(cleanup);
        emitter.onError((e) -> cleanup.run());

        try {
            List<PosOrder> activeOrders = orderRepository.findByBranchCodeAndStatusIn(
                    currentBranch, List.of("PENDING", "PREPARING")
            );
            emitter.send(SseEmitter.event()
                    .name("INITIAL_ORDERS")
                    .data(activeOrders));
            System.out.println("📺 [KDS - " + currentBranch + "] New kitchen display connected successfully.");
        } catch (IOException e) {
            cleanup.run();
        }

        return emitter;
    }

    @Scheduled(fixedRate = 30000)
    public void sendHeartbeat() {
        if (branchEmitters.isEmpty()) return;

        String pingPayload = "PING_" + LocalDateTime.now();

        branchEmitters.forEach((branchCode, emitters) -> {
            if (emitters != null && !emitters.isEmpty()) {
                for (SseEmitter emitter : emitters) {
                    try {
                        emitter.send(SseEmitter.event()
                                .name("PING")
                                .data(pingPayload));
                    } catch (IOException | IllegalStateException e) {
                        emitters.remove(emitter);
                        System.out.println("🧹 [KDS - " + branchCode + "] Removed disconnected kitchen display emitter.");
                    }
                }
            }
        });
    }

    @EventListener
    public void handleOrderCreated(OrderCreatedEvent event) {
        PosOrder order = event.order();
        String targetBranch = order.getBranchCode();

        broadcastToBranch(targetBranch, "NEW_ORDER", order);
        System.out.println("👨‍🍳 [KDS - " + targetBranch + "] New order #" + order.getId() + " broadcast to the kitchen.");
    }

    @Transactional
    public PosOrder updateKitchenStatus(Long orderId, String status) {
        String currentBranch = TenantContext.getCurrentBranch();
        String normalizedStatus = status.toUpperCase();

        if (!List.of("PREPARING", "READY").contains(normalizedStatus)) {
            throw new IllegalArgumentException("Invalid kitchen status! Allowed values: PREPARING or READY");
        }

        PosOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));

        if (!order.getBranchCode().equals(currentBranch)) {
            throw new SecurityException("Not authorized to update an order belonging to another branch!");
        }

        order.setStatus(normalizedStatus);
        PosOrder updatedOrder = orderRepository.save(order);

        broadcastToBranch(currentBranch, "ORDER_STATUS_UPDATED", updatedOrder);
        System.out.println("🔔 [KDS - " + currentBranch + "] Order #" + orderId + " is now: " + normalizedStatus);

        return updatedOrder;
    }

    private void broadcastToBranch(String branchCode, String eventName, Object data) {
        CopyOnWriteArrayList<SseEmitter> emitters = branchEmitters.get(branchCode);
        if (emitters == null || emitters.isEmpty()) return;

        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event()
                        .name(eventName)
                        .data(data));
            } catch (IOException | IllegalStateException e) {
                emitters.remove(emitter);
            }
        }
    }
}