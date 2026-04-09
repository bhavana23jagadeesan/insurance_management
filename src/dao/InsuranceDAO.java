package dao;

import model.Policy;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InsuranceDAO {

    public String authenticate(String username, String password) {
        String query = "SELECT id, role, name, email, age, disease FROM customers WHERE username = ? AND password = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int age = rs.getInt("age");
                    String disease = rs.getString("disease");
                    boolean isEligible = (age <= 60) || (disease == null || disease.equalsIgnoreCase("None"));
                    return rs.getInt("id") + "," + rs.getString("role") + "," + rs.getString("name") + "," + isEligible + "," + rs.getString("email") + "," + password + "," + age + "," + disease + "," + username;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String registerCustomer(String name, String email, String username, String password, int age, String disease) {
        // Check for duplicates
        String checkQuery = "SELECT username, email FROM customers WHERE username = ? OR email = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
            checkStmt.setString(1, username);
            checkStmt.setString(2, email);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    if (rs.getString("username").equals(username)) return "Username already taken.";
                    if (rs.getString("email").equals(email)) return "Email already registered.";
                }
            }
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }

        String query = "INSERT INTO customers (name, email, username, password, age, disease, role) VALUES (?, ?, ?, ?, ?, ?, 'USER')";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.setString(3, username);
            stmt.setString(4, password);
            stmt.setInt(5, age);
            stmt.setString(6, disease);
            if (stmt.executeUpdate() > 0) return "SUCCESS";
        } catch (SQLException e) {
            e.printStackTrace();
            return "Registration error: " + e.getMessage();
        }
        return "Registration failed.";
    }

    public List<Policy> getAllPolicies() {
        List<Policy> policies = new ArrayList<>();
        String query = "SELECT id, name, type, premium_amount, max_claim_amount FROM policies";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                policies.add(new Policy(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("type"),
                        rs.getDouble("premium_amount"),
                        rs.getDouble("max_claim_amount")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return policies;
    }

    private boolean checkCustomerExists(int customerId) {
        String query = "SELECT id FROM customers WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean checkPolicyExists(int policyId) {
        String query = "SELECT id FROM policies WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, policyId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean isUserEligible(int customerId) {
        String query = "SELECT age, disease FROM customers WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int age = rs.getInt("age");
                    String disease = rs.getString("disease");
                    return (age <= 60) || (disease == null || disease.equalsIgnoreCase("None"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private boolean checkCustomerPolicyExists(int cpId) {
        String query = "SELECT id FROM customer_policies WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, cpId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public int buyPolicy(int customerId, int policyId) throws Exception {
        if (!checkCustomerExists(customerId)) {
            throw new Exception("Customer ID " + customerId + " not found.");
        }
        if (!checkPolicyExists(policyId)) {
            throw new Exception("Policy ID " + policyId + " not found.");
        }

        String query = "INSERT INTO customer_policies (customer_id, policy_id, status) VALUES (?, ?, 'ACTIVE')";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, customerId);
            stmt.setInt(2, policyId);
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new Exception("Error purchasing policy: " + e.getMessage());
        }
        return -1;
    }

    public void payPremium(int customerPolicyId, double amount) throws Exception {
        if (!checkCustomerPolicyExists(customerPolicyId)) {
            throw new Exception("Customer Policy ID " + customerPolicyId + " not found.");
        }
        String query = "INSERT INTO premiums (customer_policy_id, amount, payment_date) VALUES (?, ?, CURRENT_DATE)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, customerPolicyId);
            stmt.setDouble(2, amount);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new Exception("Error paying premium: " + e.getMessage());
        }
    }

    public int fileClaim(int customerPolicyId, double claimAmount) throws Exception {
        if (!checkCustomerPolicyExists(customerPolicyId)) {
            throw new Exception("Customer Policy ID " + customerPolicyId + " not found.");
        }
        
        // Claim amount must be smaller than premium amount
        String premiumQuery = "SELECT p.premium_amount FROM policies p JOIN customer_policies cp ON p.id = cp.policy_id WHERE cp.id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pStmt = conn.prepareStatement(premiumQuery)) {
            pStmt.setInt(1, customerPolicyId);
            try (ResultSet rs = pStmt.executeQuery()) {
                if (rs.next()) {
                    double premium = rs.getDouble("premium_amount");
                    if (claimAmount >= premium) {
                        throw new Exception("Claim amount ($" + claimAmount + ") must be smaller than the policy premium ($" + premium + ").");
                    }
                }
            }
        }
        
        // Disease Logic: Check if user has serious disease like heart attack
        String diseaseQuery = "SELECT cu.disease FROM customers cu JOIN customer_policies cp ON cu.id = cp.customer_id WHERE cp.id = ?";
        String status = "PENDING";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement dStmt = conn.prepareStatement(diseaseQuery)) {
            dStmt.setInt(1, customerPolicyId);
            try (ResultSet rs = dStmt.executeQuery()) {
                if (rs.next()) {
                    String disease = rs.getString("disease").toLowerCase();
                    if (disease.contains("heart") || disease.contains("attack")) {
                        status = "PENDING_VERIFICATION"; // Special status for heart patients
                    }
                }
            }
        }

        String query = "INSERT INTO claims (customer_policy_id, claim_amount, status, claim_date) VALUES (?, ?, ?, CURRENT_DATE)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, customerPolicyId);
            stmt.setDouble(2, claimAmount);
            stmt.setString(3, status);
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new Exception("Error filing claim: " + e.getMessage());
        }
        return -1;
    }

    public String getClaimStatus(int claimId) throws Exception {
        String query = "SELECT status FROM claims WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, claimId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("status");
                } else {
                    return "NOT FOUND";
                }
            }
        } catch (SQLException e) {
             throw new Exception("Error fetching claim status: " + e.getMessage());
        }
    }

    public void updateClaimStatus(int claimId, String status) throws Exception {
        String query = "UPDATE claims SET status = ? WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, status);
            stmt.setInt(2, claimId);
            int rows = stmt.executeUpdate();
            if (rows == 0) throw new Exception("Claim ID " + claimId + " not found.");
        } catch (SQLException e) {
            throw new Exception("Error updating claim status: " + e.getMessage());
        }
    }

    public List<String> getAllClaims() {
        List<String> claims = new ArrayList<>();
        String query = "SELECT c.id, c.customer_policy_id, c.claim_amount, c.status, cu.name as customer_name " +
                       "FROM claims c " +
                       "JOIN customer_policies cp ON c.customer_policy_id = cp.id " +
                       "JOIN customers cu ON cp.customer_id = cu.id";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                claims.add("{\"id\":" + rs.getInt("id") + 
                           ",\"customerName\":\"" + rs.getString("customer_name") + "\"" +
                           ",\"cpId\":" + rs.getInt("customer_policy_id") + 
                           ",\"amount\":" + rs.getDouble("claim_amount") + 
                           ",\"status\":\"" + rs.getString("status") + "\"}");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return claims;
    }

    public List<String> getAllCustomers() {
        List<String> customers = new ArrayList<>();
        String query = "SELECT id, name, email, username, role FROM customers";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                customers.add("{\"id\":" + rs.getInt("id") + 
                              ",\"name\":\"" + rs.getString("name") + "\"" +
                              ",\"email\":\"" + rs.getString("email") + "\"" +
                              ",\"username\":\"" + rs.getString("username") + "\"" +
                              ",\"role\":\"" + rs.getString("role") + "\"}");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return customers;
    }

    public List<String> getCustomerPolicies(int customerId) {
        List<String> policies = new ArrayList<>();
        String query = "SELECT cp.id as cp_id, p.name, p.type, p.premium_amount, cp.status " +
                       "FROM customer_policies cp " +
                       "JOIN policies p ON cp.policy_id = p.id " +
                       "WHERE cp.customer_id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    policies.add("{\"cpId\":" + rs.getInt("cp_id") + 
                               ",\"name\":\"" + rs.getString("name") + "\"" +
                               ",\"type\":\"" + rs.getString("type") + "\"" +
                               ",\"premiumAmount\":" + rs.getDouble("premium_amount") + 
                               ",\"status\":\"" + rs.getString("status") + "\"}");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return policies;
    }

    public String getPremiumStatus(int cpId) throws Exception {
        if (!checkCustomerPolicyExists(cpId)) {
            throw new Exception("Customer Policy ID " + cpId + " not found.");
        }

        double yearlyAmount = 0;
        double totalPaid = 0;
        java.sql.Date purchaseDate = null;

        // 1. Get yearly premium amount and purchase date
        String policyQuery = "SELECT p.premium_amount, cp.purchase_date FROM policies p JOIN customer_policies cp ON p.id = cp.policy_id WHERE cp.id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(policyQuery)) {
            stmt.setInt(1, cpId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    yearlyAmount = rs.getDouble("premium_amount");
                    purchaseDate = rs.getDate("purchase_date");
                }
            }
        }

        if (purchaseDate == null) purchaseDate = java.sql.Date.valueOf(java.time.LocalDate.now().withDayOfYear(1)); // Fallback to Jan 1st

        // 2. Get total paid this year and count distinct months with payments
        String paidQuery = "SELECT SUM(amount) as total, COUNT(DISTINCT MONTH(payment_date)) as months_paid " +
                           "FROM premiums WHERE customer_policy_id = ? AND YEAR(payment_date) = YEAR(CURRENT_DATE)";
        int monthsPaid = 0;
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(paidQuery)) {
            stmt.setInt(1, cpId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    totalPaid = rs.getDouble("total");
                    monthsPaid = rs.getInt("months_paid");
                }
            }
        }

        // Calculate months elapsed since purchase (1-based index)
        java.time.LocalDate now = java.time.LocalDate.now();
        java.time.LocalDate start = purchaseDate.toLocalDate();
        long monthsElapsed = java.time.temporal.ChronoUnit.MONTHS.between(start.withDayOfMonth(1), now.withDayOfMonth(1)) + 1;
        
        // Ensure logical bounds (a policy is 12 months)
        if (monthsElapsed < 1) monthsElapsed = 1;

        double monthlyExpected = yearlyAmount / 12.0;
        double expectedSoFar = monthlyExpected * monthsElapsed;
        double pendingAmount = expectedSoFar - totalPaid;
        if (pendingAmount < 0) pendingAmount = 0;

        double remainingBalance = yearlyAmount - totalPaid;
        int remainingMonths = 12 - monthsPaid; 
        if (remainingMonths < 1 && remainingBalance > 0) remainingMonths = 1; // Last month or overdue
        
        double nextMonthlyAmount = 0;
        if (remainingMonths > 0) {
            nextMonthlyAmount = remainingBalance > 0 ? remainingBalance / remainingMonths : 0;
        } else {
            nextMonthlyAmount = remainingBalance > 0 ? remainingBalance : 0;
        }
        boolean hasExcess = totalPaid > yearlyAmount;

        return "{" +
               "\"yearlyAmount\":" + yearlyAmount + "," +
               "\"totalPaid\":" + totalPaid + "," +
               "\"remainingBalance\":" + remainingBalance + "," +
               "\"monthlyExpected\":" + monthlyExpected + "," +
               "\"expectedSoFar\":" + expectedSoFar + "," +
               "\"pendingAmount\":" + pendingAmount + "," +
               "\"monthsElapsed\":" + monthsElapsed + "," +
               "\"remainingMonths\":" + remainingMonths + "," +
               "\"nextMonthlyAmount\":" + nextMonthlyAmount + "," +
               "\"hasExcess\":" + hasExcess +
               "}";
    }

    public String getCustomerEmailByClaimId(int claimId) {
        String query = "SELECT cu.email FROM customers cu " +
                       "JOIN customer_policies cp ON cu.id = cp.customer_id " +
                       "JOIN claims c ON cp.id = c.customer_policy_id " +
                       "WHERE c.id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, claimId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getString("email");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getCustomerEmailByCPId(int cpId) {
        String query = "SELECT cu.email FROM customers cu " +
                       "JOIN customer_policies cp ON cu.id = cp.customer_id " +
                       "WHERE cp.id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, cpId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getString("email");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getCustomerEmailById(int custId) {
        String query = "SELECT email FROM customers WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, custId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getString("email");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getCustomerNameById(int custId) {
        String query = "SELECT name FROM customers WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, custId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getString("name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getPolicyNameById(int polId) {
        String query = "SELECT name FROM policies WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, polId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getString("name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getCustomerNameByCPId(int cpId) {
        String query = "SELECT cu.name FROM customers cu " +
                       "JOIN customer_policies cp ON cu.id = cp.customer_id " +
                       "WHERE cp.id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, cpId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getString("name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
