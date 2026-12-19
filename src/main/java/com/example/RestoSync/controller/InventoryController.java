package com.example.RestoSync.controller;

import com.example.RestoSync.model.Ingredient;
import com.example.RestoSync.multitenancy.TenantContext;
import com.example.RestoSync.repository.IngredientRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@PreAuthorize("hasRole('MANAGER')")
public class InventoryController {
    private final IngredientRepository ingredientRepository;

    public InventoryController(IngredientRepository ingredientRepository) {
        this.ingredientRepository = ingredientRepository;
    }

    @GetMapping
    public ResponseEntity<List<Ingredient>> getBranchInventory() {
        String currentBranch = TenantContext.getCurrentBranch();
        return ResponseEntity.ok(ingredientRepository.findByBranchCodeOrderByNameAsc(currentBranch));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<Ingredient>> getLowStockAlerts() {
        String currentBranch = TenantContext.getCurrentBranch();
        return ResponseEntity.ok(ingredientRepository.findLowStockIngredients(currentBranch));
    }

    @PostMapping
    public ResponseEntity<Ingredient> addIngredient(@RequestBody Ingredient ingredient) {
        String currentBranch = TenantContext.getCurrentBranch();
        ingredient.setBranchCode(currentBranch);
        return ResponseEntity.ok(ingredientRepository.save(ingredient));
    }

    @PatchMapping("/{id}/restock")
    public ResponseEntity<Ingredient> restockIngredient(@PathVariable Long id, @RequestParam double addedQuantity) {
        if (addedQuantity <= 0) {
            throw new IllegalArgumentException("The added quantity must be greater than zero!");
        }

        String currentBranch = TenantContext.getCurrentBranch();
        Ingredient ingredient = ingredientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ingredient not found!"));

        if (!ingredient.getBranchCode().equals(currentBranch)) {
            throw new SecurityException("Not authorized to modify the stock of another branch!");
        }

        ingredient.setStockQuantity(ingredient.getStockQuantity() + addedQuantity);
        return ResponseEntity.ok(ingredientRepository.save(ingredient));
    }
}
