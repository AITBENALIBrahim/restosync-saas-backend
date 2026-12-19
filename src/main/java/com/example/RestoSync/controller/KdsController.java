package com.example.RestoSync.controller;

import com.example.RestoSync.model.PosOrder;
import com.example.RestoSync.multitenancy.TenantContext;
import com.example.RestoSync.repository.PosOrderRepository;
import com.example.RestoSync.service.KdsService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api/kds")
public class KdsController {
    private final KdsService kdsService;
    private final PosOrderRepository orderRepository;

    public KdsController(KdsService kdsService, PosOrderRepository orderRepository) {
        this.kdsService = kdsService;
        this.orderRepository = orderRepository;
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamOrder() {
        return kdsService.connectKitchenDisplay();
    }

    @GetMapping("/orders")
    public ResponseEntity<List<PosOrder>> getKitchenQueue() {
        String currentBranch = TenantContext.getCurrentBranch();
        return ResponseEntity.ok(
                orderRepository.findByBranchCodeAndStatusIn(currentBranch, List.of("PENDING", "PREPARING"))
        );
    }

    @PatchMapping("/orders/{orderId}/status")
    public ResponseEntity<PosOrder> updateKitchenOrderStatus(
            @PathVariable Long orderId,
            @RequestParam String status) {
        return ResponseEntity.ok(kdsService.updateKitchenStatus(orderId, status));
    }
}
