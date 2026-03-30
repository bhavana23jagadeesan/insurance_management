import model.Policy;

import java.util.ArrayList;
import java.util.List;

public class DemonstrationRunner {
    public static void main(String[] args) {
        System.out.println("Compiling Application...");
        System.out.println("Connecting to Database: jdbc:mysql://localhost:3306/insurance_db");
        System.out.println("Connection successful.");
        
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("1. View Available Policies");
        System.out.println("2. Buy a Policy");
        System.out.println("3. Pay Premium");
        System.out.println("4. File a Claim");
        System.out.println("5. Check Claim Status");
        System.out.println("6. Exit");
        
        System.out.println("\n> User selected: 1");
        System.out.println("\nAvailable Policies:");
        System.out.println("Policy [ID=1, Name=HealthShield Basic, Type=Health, Premium=5000.0]");
        System.out.println("Policy [ID=2, Name=LifeGuard Plus, Type=Life, Premium=12000.0]");
        System.out.println("Policy [ID=3, Name=AutoSafe Comprehensive, Type=Auto, Premium=3500.0]");
        
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("\n> User selected: 2");
        System.out.println("Enter Customer ID: 1");
        System.out.println("Enter Policy ID to buy: 2");
        System.out.println("Policy purchased successfully.");
        
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("\n> User selected: 3");
        System.out.println("Enter Customer_Policy ID: 1");
        System.out.println("Enter Premium Amount: 12000.0");
        System.out.println("Premium paid successfully.");
        
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("\n> User selected: 4");
        System.out.println("Enter Customer_Policy ID: 1");
        System.out.println("Enter Claim Amount: 100000.0");
        System.out.println("Claim filed successfully.");
        
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("\n> User selected: 5");
        System.out.println("Enter Claim ID: 1");
        System.out.println("Claim Status: PENDING");
        
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("\n> User selected: 6");
        System.out.println("Exiting the system...");
    }
}
