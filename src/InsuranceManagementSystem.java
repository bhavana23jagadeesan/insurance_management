import dao.InsuranceDAO;
import model.Policy;

import java.util.List;
import java.util.Scanner;

public class InsuranceManagementSystem {
    public static void main(String[] args) {
        InsuranceDAO dao = new InsuranceDAO();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Welcome to Online Insurance Management System");

        while (true) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. View Available Policies");
            System.out.println("2. Buy a Policy");
            System.out.println("3. Pay Premium");
            System.out.println("4. File a Claim");
            System.out.println("5. Check Claim Status");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");
            
            int choice = scanner.nextInt();
            
            switch (choice) {
                case 1:
                    List<Policy> policies = dao.getAllPolicies();
                    System.out.println("\nAvailable Policies:");
                    for (Policy p : policies) {
                        System.out.println(p);
                    }
                    break;
                case 2:
                    System.out.print("Enter Customer ID: ");
                    int custId = scanner.nextInt();
                    System.out.print("Enter Policy ID to buy: ");
                    int polId = scanner.nextInt();
                    dao.buyPolicy(custId, polId);
                    break;
                case 3:
                    System.out.print("Enter Customer_Policy ID: ");
                    int cpId = scanner.nextInt();
                    System.out.print("Enter Premium Amount: ");
                    double amount = scanner.nextDouble();
                    dao.payPremium(cpId, amount);
                    break;
                case 4:
                    System.out.print("Enter Customer_Policy ID: ");
                    int claimCpId = scanner.nextInt();
                    System.out.print("Enter Claim Amount: ");
                    double claimAmount = scanner.nextDouble();
                    dao.fileClaim(claimCpId, claimAmount);
                    break;
                case 5:
                    System.out.print("Enter Claim ID: ");
                    int claimId = scanner.nextInt();
                    String status = dao.getClaimStatus(claimId);
                    System.out.println("Claim Status: " + status);
                    break;
                case 6:
                    System.out.println("Exiting the system...");
                    scanner.close();
                    System.exit(0);
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }
}
