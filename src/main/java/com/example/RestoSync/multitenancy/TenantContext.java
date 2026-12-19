package com.example.RestoSync.multitenancy;

public class TenantContext {
    private static final ThreadLocal<String> CURRENT_BRANCH = new ThreadLocal<>();

    public static void setCurrentBranch(String branchId) {
        CURRENT_BRANCH.set(branchId);
    }

    public static String getCurrentBranch() {
        String branch = CURRENT_BRANCH.get();
        return branch != null ? branch : "AGADIR-MAIN";
    }

    public static void clear() {
        CURRENT_BRANCH.remove();
    }
}
