package com.example.RestoSync.controller;

import com.example.RestoSync.model.Product;
import com.example.RestoSync.service.MenuService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu")
public class MenuController {
    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping
    public ResponseEntity<List<Product>> getMenuForCustomers() {
        return ResponseEntity.ok(menuService.getAvailableMenuForCustomers());
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Product>> getMenuByCategory(@PathVariable String category) {
        return ResponseEntity.ok(menuService.getProductsByCategory(category));
    }

    // متاح للمدير فقط لإدارة كامل القائمة
    @GetMapping("/manage")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<Product>> getFullMenuForManager() {
        return ResponseEntity.ok(menuService.getAllProductsForManager());
    }

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        return ResponseEntity.ok(menuService.addProduct(product));
    }

    @PatchMapping("/{productId}/availability")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Product> updateAvailability(
            @PathVariable Long productId,
            @RequestParam boolean available) {
        return ResponseEntity.ok(menuService.toggleProductAvailability(productId, available));
    }
}
