package com.example.RestoSync.service;

import com.example.RestoSync.model.Product;
import com.example.RestoSync.multitenancy.TenantContext;
import com.example.RestoSync.repository.ProductRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MenuService {
    private final ProductRepository productRepository;

    public MenuService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Cacheable(
            value = "branchMenuCache",
            key = "T(com.example.RestoSync.multitenancy.TenantContext).getCurrentBranch()"
    )
    public List<Product> getAvailableMenuForCustomers() {
        String currentBranch = TenantContext. getCurrentBranch();
        System.out.println("🗄[Database Hit - " + currentBranch + "] Fetch the list from the database and store it in cache...");
        return productRepository.findByBranchCodeAndAvailableTrueOrderByCategoryAsc(currentBranch);
    }

    public List<Product> getAllProductsForManager() {
        String currentBranch = TenantContext. getCurrentBranch();
        return productRepository. findByBranchCodeOrderByCategoryAsc(currentBranch);
    }

    public List<Product> getProductsByCategory(String category) {
        String currentBranch = TenantContext. getCurrentBranch();
        return productRepository.findByBranchCodeAndCategoryIgnoreCaseAndAvailableTrue(currentBranch, category);
    }

    @Transactional
    @CacheEvict(
            value = "branchMenuCache",
            key = "T(com.example.RestoSync.multitenancy.TenantContext).getCurrentBranch()"
    )
    public Product addProduct(Product product) {
        if (product.getPrice() <= 0) {
            throw new IllegalArgumentException("Product price must be greater than zero!");
        }
        String currentBranch = TenantContext. getCurrentBranch();
        product.setBranchCode(currentBranch);
        product.setAvailable(true);

        Product saved = productRepository. save(product);
        System.out.println("[Menu - " + currentBranch + "] The product '" + saved.getName() + "' has been added and the cache has been updated.");
        return saved;
    }

    @Transactional
    @CacheEvict(
            value = "branchMenuCache",
            key = "T(com.example.RestoSync.multitenancy.TenantContext).getCurrentBranch()"
    )
    public Product toggleProductAvailability(Long productId, boolean available) {
        String currentBranch = TenantContext. getCurrentBranch();
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with number: " + productId));

        if (!product.getBranchCode().equals(currentBranch)) {
            throw new SecurityException("It is not authorized to modify a product belonging to another branch!");
        }

        product.setAvailable(available);
        return productRepository. save(product);
    }
}
