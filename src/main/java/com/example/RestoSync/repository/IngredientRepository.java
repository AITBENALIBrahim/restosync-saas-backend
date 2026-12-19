package com.example.RestoSync.repository;

import com.example.RestoSync.model.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
    Optional<Ingredient> findByNameIgnoreCaseAndBranchCode(String name, String branchCode);

    List<Ingredient> findByBranchCodeOrderByNameAsc(String branchCode);

    @Query("SELECT i FROM Ingredient i WHERE i.branchCode = :branchCode AND i.stockQuantity <= i.minThreshold")
    List<Ingredient> findLowStockIngredients(@Param("branchCode") String branchCode);
}
