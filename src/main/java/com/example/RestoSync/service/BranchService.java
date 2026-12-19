package com.example.RestoSync.service;

import com.example.RestoSync.model.Branch;
import com.example.RestoSync.repository.BranchRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BranchService {
    private final BranchRepository branchRepository;

    public BranchService(BranchRepository branchRepository) {
        this.branchRepository = branchRepository;
    }

    public List<Branch> getAllBranches() {
        return branchRepository.findAll();
    }

    public Branch createBranch(Branch branch) {
        if (branchRepository.findByBranchCode(branch.getBranchCode()).isPresent()) {
            throw new RuntimeException("Error: Branch code '" + branch.getBranchCode() + "' already exists!");
        }
        System.out.println("[Multi-Tenancy] New branch created successfully: " + branch.getName() + " in " + branch.getCity());
        return branchRepository.save(branch);
    }
}
