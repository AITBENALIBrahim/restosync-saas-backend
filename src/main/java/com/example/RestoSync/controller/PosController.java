package com.example.RestoSync.controller;

import com.example.RestoSync.dto.OrderRequest;
import com.example.RestoSync.model.PosOrder;
import com.example.RestoSync.service.PosService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/pos/orders")
public class PosController {
    private final PosService posService;

    public PosController(PosService posService) {
        this.posService = posService;
    }

    @PostMapping("/create")
    public ResponseEntity<PosOrder> submitOrder(@RequestBody OrderRequest orderRequest) {
        return ResponseEntity.ok(posService.createOrder(orderRequest));
    }

    @GetMapping
    public ResponseEntity<List<PosOrder>> getAllBranchOrders() {
        return ResponseEntity.ok(posService.getCurrentBranchOrders());
    }

    @GetMapping("/active")
    public ResponseEntity<List<PosOrder>> getActiveOrders() {
        return ResponseEntity.ok(posService.getActiveOrdersForBranch());
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<PosOrder> updateStatus(@PathVariable Long orderId, @RequestParam String status) {
        return ResponseEntity.ok(posService.updateOrderStatus(orderId, status));
    }
}
