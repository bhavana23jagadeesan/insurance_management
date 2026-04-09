import dao.InsuranceDAO;
import model.Policy;

import java.util.List;
import java.util.Scanner;

public class InsuranceManagementSystem {
    public static void main(String[] args) {
        InsuranceDAO dao = new InsuranceDAO();
        Scanner scanner = new Scanner(System.in);
        int loggedInCustomerId = -1;

        System.out.println("=============================================");
        System.out.println(" Welcome to Online Insurance Management System");
        System.out.println("=============================================\n");

        while (loggedInCustomerId == -1) {
            System.out.println("1. Login");
            System.out.println("2. Sign Up");
            System.out.println("3. Exit");
            System.out.print("Select an option: ");
            int initChoice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            if (initChoice == 1) {
                System.out.print("Enter Username: ");
                String user = scanner.nextLine();
                System.out.print("Enter Password: ");
                String pass = scanner.nextLine();
                String authData = dao.authenticate(user, pass);
                if (authData != null) {
                    loggedInCustomerId = Integer.parseInt(authData.split(",")[0]);
                    System.out.println("Login Successful!\n");
                } else {
                    System.out.println("Invalid Username or Password.\n");
                }
            } else if (initChoice == 2) {
                System.out.print("Enter Full Name: ");
                String name = scanner.nextLine();
                System.out.print("Enter Email: ");
                String email = scanner.nextLine();
                System.out.print("Enter Username: ");
                String user = scanner.nextLine();
                System.out.print("Enter Password: ");
                String pass = scanner.nextLine();
                System.out.print("Enter Age: ");
        int age = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Enter Pre-existing Disease (if any): ");
        String disease = scanner.nextLine();
        String result = dao.registerCustomer(name, email, user, pass, age, disease);
        if ("SUCCESS".equals(result)) {
                    System.out.println("Registration Successful! You can now log in.\n");
                } else {
                    System.out.println("Registration Failed: " + result + "\n");
                }
            } else if (initChoice == 3) {
                System.out.println("Exiting the system...");
                System.exit(0);
            }
        }

        while (true) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. View Available Policies");
            System.out.println("2. Buy a Policy");
            System.out.println("3. Pay Premium");
            System.out.println("4. File a Claim");
            System.out.println("5. Check Claim Status");
            System.out.println("6. Logout & Exit");
            System.out.print("Enter your choice: ");
            
            int choice = scanner.nextInt();
            
            try {
                switch (choice) {
                    case 1:
                        List<Policy> policies = dao.getAllPolicies();
                        System.out.println("\nAvailable Policies:");
                        for (Policy p : policies) {
                            System.out.println(p);
                        }
                        break;
                    case 2:
                        System.out.print("Enter Policy ID to buy: ");
                        int polId = scanner.nextInt();
                        dao.buyPolicy(loggedInCustomerId, polId);
                        System.out.println("Policy purchased successfully!");
                        break;
                    case 3:
                        System.out.print("Enter Customer_Policy ID: ");
                        int cpId = scanner.nextInt();
                        System.out.print("Enter Premium Amount: ");
                        double amount = scanner.nextDouble();
                        dao.payPremium(cpId, amount);
                        System.out.println("Premium paid successfully.");
                        break;
                    case 4:
                        System.out.print("Enter Customer_Policy ID: ");
                        int claimCpId = scanner.nextInt();
                        System.out.print("Enter Claim Amount: ");
                        double claimAmount = scanner.nextDouble();
                        dao.fileClaim(claimCpId, claimAmount);
                        System.out.println("Claim filed successfully.");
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
            } catch (Exception e) {
                System.out.println("[Error] " + e.getMessage());
            }
        }
    }
}
