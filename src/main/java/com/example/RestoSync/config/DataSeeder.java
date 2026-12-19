package com.example.RestoSync.config;

import com.example.RestoSync.model.*;
import com.example.RestoSync.multitenancy.TenantContext;
import com.example.RestoSync.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final TableRepository tableRepository;
    private final IngredientRepository ingredientRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      BranchRepository branchRepository,
                      TableRepository tableRepository,
                      IngredientRepository ingredientRepository,
                      ProductRepository productRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.branchRepository = branchRepository;
        this.tableRepository = tableRepository;
        this.ingredientRepository = ingredientRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // Check if data is already initialized to avoid duplication upon restart
        if (userRepository.count() > 0 || branchRepository.count() > 0) {
            System.out.println("[DataSeeder] The database already contains data; automatic initialization has been skipped.");
            return;
        }

        String defaultBranch = "AGADIR-01";
        TenantContext.setCurrentBranch(defaultBranch);

        try {
            System.out.println("[DataSeeder] Starting default data initialization for the RestoSync Morocco platform...");

            // 1. Create three staff accounts (Manager, Cashier, Chef)
            User manager = new User();
            manager.setUsername("admin_agadir");
            manager.setPassword(passwordEncoder.encode("Admin123!"));
            manager.setRoles(Set.of("ROLE_MANAGER"));

            User cashier = new User();
            cashier.setUsername("cashier_agadir");
            cashier.setPassword(passwordEncoder.encode("Cashier123!"));
            cashier.setRoles(Set.of("ROLE_CASHIER"));

            User chef = new User();
            chef.setUsername("chef_agadir");
            chef.setPassword(passwordEncoder.encode("Chef123!"));
            chef.setRoles(Set.of("ROLE_KITCHEN"));

            userRepository.saveAll(List.of(manager, cashier, chef));

            // 2. Create the main branch (Agadir)
            Branch agadirBranch = new Branch();
            agadirBranch.setBranchCode(defaultBranch);
            agadirBranch.setName("RestoSync Marina Agadir");
            agadirBranch.setCity("Agadir");
            branchRepository.save(agadirBranch); // 3. Create 8 tables for the branch
            for (int i = 1; i <= 8; i++) {
                TableEntity table = new TableEntity();
                table.setTableNumber(i);
                table.setCapacity(i <= 4 ? 2 : 4);
                table.setReserved(false);
                table.setBranchCode(defaultBranch);
                tableRepository.save(table);
            }

            // 4. Add raw ingredients to the branch inventory
            Ingredient beef = new Ingredient(null, "Beef", 25.0, 5.0, "KG", defaultBranch);
            Ingredient chicken = new Ingredient(null, "Local Chicken", 30.0, 6.0, "KG", defaultBranch);
            Ingredient mintTea = new Ingredient(null, "Green Tea with Mint", 15.0, 2.0, "KG", defaultBranch);
            ingredientRepository.saveAll(List.of(beef, chicken, mintTea));

            // 5. Add menu items, linking each item to its recipe (ingredients)
            Product beefTagine = new Product();
            beefTagine.setName("Beef Tagine with Prunes and Almonds");
            beefTagine.setDescription("A traditional Moroccan tagine, slow-cooked with honeyed prunes and toasted almonds");
            beefTagine.setPrice(85.0);
            beefTagine.setCategory("TAGINES");
            beefTagine.setImageUrl("https://images.unsplash.com/photo-1541518763669-27fef04b14ea");
            beefTagine.setAvailable(true);
            beefTagine.setBranchCode(defaultBranch);
            beefTagine.setRecipe(List.of(
                    new Product.RecipeItem("Beef", 0.35)
            ));

            Product chickenTagine = new Product();
            chickenTagine.setName("Chicken Tagine with Preserved Lemon and Olives");
            chickenTagine.setDescription("Chicken braised with saffron, red olives, and preserved lemon");
            chickenTagine.setPrice(70.0);
            chickenTagine.setCategory("TAGINES");
            chickenTagine.setImageUrl("https://images.unsplash.com/photo-1511690656952-34342bb7c2f2");
            chickenTagine.setAvailable(true);
            chickenTagine.setBranchCode(defaultBranch);
            chickenTagine.setRecipe(List.of(
                    new Product.RecipeItem("Free-range chicken", 0.40)
            ));

            Product moroccanTea = new Product();
            moroccanTea.setName("Moroccan Mint Tea");
            moroccanTea.setDescription("Green tea with fresh mint, prepared in the authentic Moroccan style");
            moroccanTea.setPrice(20.0);
            moroccanTea.setCategory("DRINKS");
            moroccanTea.setImageUrl("https://images.unsplash.com/photo-1576092768241-dec231879fc3");
            moroccanTea.setAvailable(true);
            moroccanTea.setBranchCode(defaultBranch);
            moroccanTea.setRecipe(List.of(
                    new Product.RecipeItem("Green tea and mint", 0.05)
            ));

            productRepository.saveAll(List.of(beefTagine, chickenTagine, moroccanTea));

            System.out.println("[DataSeeder] Initialization completed successfully! Ready-to-use accounts: admin_agadir / cashier_agadir / chef_agadir");

        } finally {
            // Clean up the thread after completion to maintain branch isolation
            TenantContext.clear();
        }
    }
}
