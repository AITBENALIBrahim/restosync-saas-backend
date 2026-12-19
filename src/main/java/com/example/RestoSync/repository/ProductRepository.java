package com.example.RestoSync.repository;

import com.example.RestoSync.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByBranchCodeAndAvailableTrueOrderByCategoryAsc(String branchCode);

    List<Product> findByBranchCodeOrderByCategoryAsc(String branchCode);

    List<Product> findByBranchCodeAndCategoryIgnoreCaseAndAvailableTrue(String branchCode, String category);
}
