import dao.DbConnection;
import java.io.BufferedReader;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.Statement;

public class SetupDb {
    public static void main(String[] args) {
        System.out.println("Starting Database Setup...");
        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement();
             BufferedReader br = new BufferedReader(new FileReader("../setup.sql"))) {
            
            StringBuilder sql = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("--")) continue;
                sql.append(line).append(" ");
                if (line.endsWith(";")) {
                    System.out.println("Executing: " + sql.toString());
                    stmt.execute(sql.toString());
                    sql.setLength(0); // clear buffer
                }
            }
            System.out.println("Database setup completed successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error setting up database: " + e.getMessage());
        }
    }
}
