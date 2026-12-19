package com.example.RestoSync.health;

import com.example.RestoSync.repository.BranchRepository;
import com.example.RestoSync.repository.IngredientRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component("restoSyncBusinessHealth")
public class RestoSyncHealthIndicator implements HealthIndicator {

    private final BranchRepository branchRepository;
    private final IngredientRepository ingredientRepository;

    public RestoSyncHealthIndicator(BranchRepository branchRepository,
                                    IngredientRepository ingredientRepository) {
        this.branchRepository = branchRepository;
        this.ingredientRepository = ingredientRepository;
    }

    @Override
    public @Nullable Health health() {
        try {
            long totalBranches = branchRepository.count();
            long totalIngredients = ingredientRepository.count();

            if (totalBranches == 0) {
                return Health.up()
                        .withDetail("status", "The system is operational, but no branches have been registered yet")
                        .withDetail("registeredBranches", 0)
                        .build();
            }

            return Health.up()
                    .withDetail("platform", "RestoSync Morocco SaaS")
                    .withDetail("registeredBranches", totalBranches)
                    .withDetail("trackedIngredients", totalIngredients)
                    .withDetail("multiTenancyMode", "ThreadLocal Header Isolation (X-Branch-Id)")
                    .build();

        } catch (Exception e) {
            return Health.down(e)
                    .withDetail("error", "Failed to connect to the RestoSync database")
                    .build();
        }
    }
}
