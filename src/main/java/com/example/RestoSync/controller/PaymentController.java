package com.example.RestoSync.controller;

import com.example.RestoSync.dto.PaymentRequest;
import com.example.RestoSync.model.Payment;
import com.example.RestoSync.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/pay")
    public ResponseEntity<Payment> payOrder(@RequestBody PaymentRequest request) {
        return ResponseEntity.ok(paymentService.processPayment(request));
    }

    @GetMapping
    public ResponseEntity<List<Payment>> getAllBranchPayments() {
        return ResponseEntity.ok(paymentService.getBranchPayments());
    }

    @GetMapping("/receipt/{reference}")
    public ResponseEntity<Payment> getReceipt(@PathVariable String reference) {
        return ResponseEntity.ok(paymentService.getPaymentByReference(reference));
    }
}
