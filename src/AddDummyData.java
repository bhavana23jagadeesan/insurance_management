import dao.DbConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AddDummyData {
    public static void main(String[] args) {
        String[] customerNames = {
            "Alice Brown", "Bob White", "Charlie Black", "David Green", "Eve Grey",
            "Frank Blue", "Grace Red", "Henry Gold", "Ivy Silver", "Jack Bronze"
        };
        
        String[] policyNames = {
            "TravelSafe Basic", "HomeSecure Plus", "PetLife Essential", "DentalShield", "VisionGuard",
            "BusinessPro", "CyberProtect", "FamilyGlow", "SeniorCare", "YouthDrive"
        };
        
        String[] policyTypes = {
            "Travel", "Home", "Pet", "Dental", "Vision",
            "Business", "Cyber", "Family", "Health", "Auto"
        };
        
        double[] premiums = {
            1200.0, 8500.0, 300.0, 450.0, 200.0,
            15000.0, 5000.0, 7000.0, 9000.0, 4000.0
        };

        try (Connection conn = DbConnection.getConnection()) {
            // Add Customers
            String custSql = "INSERT INTO customers (name, email, username, password) VALUES (?, ?, ?, 'password123')";
            try (PreparedStatement pstmt = conn.prepareStatement(custSql)) {
                for (String name : customerNames) {
                    String username = name.toLowerCase().replace(" ", "");
                    pstmt.setString(1, name);
                    pstmt.setString(2, username + "@example.com");
                    pstmt.setString(3, username);
                    pstmt.executeUpdate();
                }
            }
            System.out.println("10 Customers added successfully.");

            // Add Policies
            String polSql = "INSERT INTO policies (name, type, premium_amount) VALUES (?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(polSql)) {
                for (int i = 0; i < policyNames.length; i++) {
                    pstmt.setString(1, policyNames[i]);
                    pstmt.setString(2, policyTypes[i]);
                    pstmt.setDouble(3, premiums[i]);
                    pstmt.executeUpdate();
                }
            }
            System.out.println("10 Policies added successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
