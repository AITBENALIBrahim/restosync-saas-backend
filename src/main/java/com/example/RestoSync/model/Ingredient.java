package com.example.RestoSync.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "ingredients",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"branch_code", "name"})
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private double stockQuantity;

    @Column(nullable = false)
    private double minThreshold = 5.0;

    @Column(nullable = false)
    private String unit;

    @Column(name = "branch_code", nullable = false)
    private String branchCode;
}
