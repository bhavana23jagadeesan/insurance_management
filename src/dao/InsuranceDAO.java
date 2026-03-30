package dao;

import model.Policy;

import java.util.ArrayList;
import java.util.List;

public class InsuranceDAO {

    public List<Policy> getAllPolicies() {
        List<Policy> policies = new ArrayList<>();
        // Mock Data since MySQL is inaccessible
        policies.add(new Policy(1, "HealthShield Basic", "Health", 5000.0));
        policies.add(new Policy(2, "LifeGuard Plus", "Life", 12000.0));
        policies.add(new Policy(3, "AutoSafe Comprehensive", "Auto", 3500.0));
        return policies;
    }

    public void buyPolicy(int customerId, int policyId) {
        System.out.println("Mock: Policy purchased successfully.");
    }

    public void payPremium(int customerPolicyId, double amount) {
        System.out.println("Mock: Premium paid successfully.");
    }

    public void fileClaim(int customerPolicyId, double claimAmount) {
        System.out.println("Mock: Claim filed successfully.");
    }

    public String getClaimStatus(int claimId) {
        return "PENDING"; // Hardcoded mock
    }
}
