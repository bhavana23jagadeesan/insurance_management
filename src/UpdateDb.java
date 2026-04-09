import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class UpdateDb {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/insurance_db";
        String user = "root";
        String pass = "root";
        try (Connection conn = DriverManager.getConnection(url, user, pass);
             Statement stmt = conn.createStatement()) {
            
            System.out.println("Adding columns to customers...");
            try {
                stmt.execute("ALTER TABLE customers ADD COLUMN age INT DEFAULT 0");
                stmt.execute("ALTER TABLE customers ADD COLUMN disease VARCHAR(100) DEFAULT 'NONE'");
                System.out.println("age and disease columns added.");
            } catch (Exception e) {
                System.out.println("Columns might already exist in customers: " + e.getMessage());
            }

            System.out.println("Adding max_claim_amount to policies...");
            try {
                stmt.execute("ALTER TABLE policies ADD COLUMN max_claim_amount DOUBLE DEFAULT 50000.0");
                System.out.println("max_claim_amount added.");
                
                // Update existing policies to have specific max claim amounts
                stmt.execute("UPDATE policies SET max_claim_amount = 50000 WHERE id = 1");
                stmt.execute("UPDATE policies SET max_claim_amount = 100000 WHERE id = 2");
                stmt.execute("UPDATE policies SET max_claim_amount = 30000 WHERE id = 3");
            } catch (Exception e) {
                System.out.println("Column might already exist in policies: " + e.getMessage());
            }

            System.out.println("Updating admin user...");
            stmt.execute("INSERT INTO customers (name, email, username, password, role, age, disease) " +
                         "VALUES ('Admin User', 'admin@example.com', 'admin', 'admin123', 'ADMIN', 30, 'NONE') " +
                         "ON DUPLICATE KEY UPDATE role = 'ADMIN'");

            System.out.println("Adding purchase_date to customer_policies...");
            try {
                stmt.execute("ALTER TABLE customer_policies ADD COLUMN purchase_date DATE DEFAULT (CURRENT_DATE)");
                System.out.println("purchase_date added.");
            } catch (Exception e) {
                System.out.println("Column purchase_date might already exist: " + e.getMessage());
            }
            
            System.out.println("Database updated successfully.");
            
            System.out.println("\n--- Current Customers List ---");
            try (java.sql.ResultSet rs = stmt.executeQuery("SELECT id, name, email FROM customers")) {
                while (rs.next()) {
                    System.out.println("ID: " + rs.getInt("id") + " | Name: " + rs.getString("name") + " | Email: " + rs.getString("email"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
