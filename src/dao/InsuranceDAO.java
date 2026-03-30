package dao;

import db.DatabaseConfig;
import model.Claim;
import model.Policy;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InsuranceDAO {

    public List<Policy> getAllPolicies() {
        List<Policy> policies = new ArrayList<>();
        String query = "SELECT * FROM policies";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                policies.add(new Policy(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("type"),
                    rs.getDouble("premium_amount")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return policies;
    }

    public void buyPolicy(int customerId, int policyId) {
        String query = "INSERT INTO customer_policies (customer_id, policy_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, customerId);
            pstmt.setInt(2, policyId);
            pstmt.executeUpdate();
            System.out.println("Policy purchased successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void payPremium(int customerPolicyId, double amount) {
        String query = "INSERT INTO premiums (customer_policy_id, amount, payment_date) VALUES (?, ?, CURDATE())";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, customerPolicyId);
            pstmt.setDouble(2, amount);
            pstmt.executeUpdate();
            System.out.println("Premium paid successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void fileClaim(int customerPolicyId, double claimAmount) {
        String query = "INSERT INTO claims (customer_policy_id, claim_amount, claim_date) VALUES (?, ?, CURDATE())";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, customerPolicyId);
            pstmt.setDouble(2, claimAmount);
            pstmt.executeUpdate();
            System.out.println("Claim filed successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String getClaimStatus(int claimId) {
        String query = "SELECT status FROM claims WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, claimId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("status");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Not Found";
    }
}
