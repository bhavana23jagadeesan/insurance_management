import dao.DbConnection;
import java.sql.Connection;
import java.sql.Statement;

public class CleanTransactions {
    public static void main(String[] args) {
        System.out.println("Cleaning transaction tables...");
        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Disable foreign key checks temporarily to clear tables easily
            stmt.execute("SET FOREIGN_KEY_CHECKS = 0;");
            
            System.out.println("Truncating premiums...");
            stmt.execute("TRUNCATE TABLE premiums;");
            
            System.out.println("Truncating claims...");
            stmt.execute("TRUNCATE TABLE claims;");
            
            System.out.println("Truncating customer_policies...");
            stmt.execute("TRUNCATE TABLE customer_policies;");
            
            stmt.execute("SET FOREIGN_KEY_CHECKS = 1;");
            
            System.out.println("Database transactions cleaned successfully. You have a fresh start!");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error cleaning database: " + e.getMessage());
        }
    }
}
