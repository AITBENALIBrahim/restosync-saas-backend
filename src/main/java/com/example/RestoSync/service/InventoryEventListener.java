package com.example.RestoSync.service;

import com.example.RestoSync.event.OrderItemDto;
import com.example.RestoSync.event.OrderPaidEvent;
import com.example.RestoSync.model.Product;
import com.example.RestoSync.repository.IngredientRepository;
import com.example.RestoSync.repository.ProductRepository;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryEventListener {
    private final IngredientRepository ingredientRepository;
    private final ProductRepository productRepository;

    public InventoryEventListener(IngredientRepository ingredientRepository,
                                  ProductRepository productRepository) {
        this.ingredientRepository = ingredientRepository;
        this.productRepository = productRepository;
    }

    @Async
    @EventListener
    @Transactional
    public void handleOrderPaidAndDeductStock(OrderPaidEvent event) {
        String targetBranch = event.branchCode();
        System.out.println("[Async Inventory - " + targetBranch + " | Thread: " + Thread.currentThread().getName() +
                "] Starting stock deduction for paid order #" + event.orderId());

        try {
            for (OrderItemDto soldItem : event.items()) {
                Product product = productRepository.findById(soldItem.productId()).orElse(null);

                if (product == null || product.getRecipe() == null || product.getRecipe().isEmpty()) {
                    System.out.println("The product '" + soldItem.productName() + "' does not have a defined recipe.");
                    continue;
                }

                // Deduct each ingredient in the product's recipe from the branch's inventory
                for (Product.RecipeItem recipeItem : product.getRecipe()) {
                    double totalToDeduct = recipeItem.getQuantityRequired() * soldItem.quantity(); ingredientRepository.findByNameIgnoreCaseAndBranchCode(recipeItem.getIngredientName(), targetBranch)
                            .ifPresentOrElse(ingredient -> {
                                double updatedStock = Math.max(0.0, ingredient.getStockQuantity() - totalToDeduct);
                                ingredient.setStockQuantity(Math.round(updatedStock * 1000.0) / 1000.0);
                                ingredientRepository.save(ingredient);

                                System.out.println("[" + targetBranch + "] Deducted " + totalToDeduct + " " + ingredient.getUnit() +
                                        " of '" + ingredient.getName() + "' | Remaining: " + ingredient.getStockQuantity());

                                // Low stock alert
                                if (ingredient.getStockQuantity() <= ingredient.getMinThreshold()) {
                                    System.err.println("[Low Stock Alert - " + targetBranch + "] Ingredient '" +
                                            ingredient.getName() + "' has reached: " + ingredient.getStockQuantity() + " " + ingredient.getUnit());
                                }
                            }, () -> System.err.println("Ingredient '" + recipeItem.getIngredientName() + "' is not registered in the inventory for branch " + targetBranch));
                }
            }
            System.out.println("[Inventory - " + targetBranch + "] Inventory update completed for order #" + event.orderId());

        } catch (Exception e) {
            System.err.println("[Inventory Error] Failed to update inventory for order #" + event.orderId() + ": " + e.getMessage());
        }
    }
}
