import dao.DbConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class CheckUsers {
    public static void main(String[] args) {
        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, name, username FROM customers")) {
            System.out.println("Customers in database:");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id") + ", Name: " + rs.getString("name") + ", Username: " + rs.getString("username"));
            }
            
            ResultSet rsPol = stmt.executeQuery("SELECT id, name FROM policies");
            System.out.println("\nPolicies in database:");
            while (rsPol.next()) {
                System.out.println("ID: " + rsPol.getInt("id") + ", Name: " + rsPol.getString("name"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
