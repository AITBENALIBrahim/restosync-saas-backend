package com.example.RestoSync.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private double price;

    @Column(nullable = false)
    private String category; // مثال: TAGINES, GRILLS, DRINKS, DESSERTS

    private String imageUrl;

    @Column(nullable = false)
    private boolean available = true;

    @Column(nullable = false)
    private String branchCode;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "product_recipes", joinColumns = @JoinColumn(name = "product_id"))
    private List<RecipeItem> recipe = new ArrayList<>();

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecipeItem {
        private String ingredientName;
        private double quantityRequired;
    }
}
