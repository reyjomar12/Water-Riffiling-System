package main;

import config.config;
import java.util.Scanner;
import java.util.List;
import java.util.Map;

public class main {

    public static void viewUsers() {
        String Query = "SELECT u_id, u_name, u_email, u_type, u_status FROM tbl_user";
        String[] headers = {"ID", "Name", "Email", "Type", "Status"};
        String[] columns = {"u_id", "u_name", "u_email", "u_type", "u_status"};
        config conf = new config();
        conf.viewRecords(Query, headers, columns);
    }

    public static void main(String[] args) {
        config con = new config();
        con.connectDB();
        int choice;
        char cont;
        Scanner sc = new Scanner(System.in);

        do {
            System.out.println("\n===== WATER REFILLING STATION SYSTEM =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            while (!sc.hasNextInt()) {
                System.out.println("Invalid input. Please enter a number only.");
                sc.next();
            }
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    System.out.print("Enter Email: ");
                    String em = sc.next();
                    System.out.print("Enter Password: ");
                    String pas = sc.next();

                    String qry = "SELECT * FROM tbl_user WHERE u_email = ? AND u_pass = ?";
                    List<Map<String, Object>> result = con.fetchRecords(qry, em, pas);

                    if (result.isEmpty()) {
                        System.out.println("❌ Invalid login credentials!");
                    } else {
                        Map<String, Object> user = result.get(0);
                        String stat = user.get("u_status").toString();
                        String type = user.get("u_type").toString();

                        if (stat.equalsIgnoreCase("Pending")) {
                            System.out.println("⚠️  Account is pending. Contact the admin!");
                        } else {
                            System.out.println("✅ Login successful! Welcome, " + user.get("u_name"));

                            // Launch the correct dashboard
                            if (type.equalsIgnoreCase("Admin")) {
                                Admin admin = new Admin();
                                admin.admin(); // open admin menu
                            } else if (type.equalsIgnoreCase("Cashier")) {
                                Cashier cashier = new Cashier();
                                int userId = Integer.parseInt(user.get("u_id").toString());
                                cashier.cashier(userId); // open cashier menu
                            }
                        }
                    }
                    break;

                case 2:
                    System.out.print("Enter Name: ");
                    String name = sc.next();
                    System.out.print("Enter Email: ");
                    String email = sc.next();

                    
                    while (true) {
                        String qryEmail = "SELECT * FROM tbl_user WHERE u_email = ?";
                        List<Map<String, Object>> resultEmail = con.fetchRecords(qryEmail, email);

                        if (resultEmail.isEmpty()) {
                            break;
                        } else {
                            System.out.print("Email already exists, enter another Email: ");
                            email = sc.next();
                        }
                    }

                    System.out.print("Enter Password: ");
                    String pass = sc.next();

                    System.out.print("Enter Type (1 - Admin, 2 - Cashier): ");
                    int typeChoice = sc.nextInt();
                    while (typeChoice < 1 || typeChoice > 2) {
                        System.out.print("Invalid choice! Enter 1 or 2 only: ");
                        typeChoice = sc.nextInt();
                    }

                    String userType = (typeChoice == 1) ? "Admin" : "Cashier";
                    
                    String hashedPassword = con.hashPassword(pass);
                    String sql = "INSERT INTO tbl_user (u_name, u_email, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?)";
                    con.addRecord(sql, name, email, userType, "Pending", hashedPassword);
                    
                    
                    

                    System.out.println("✅ Registration complete! Wait for admin approval.");
                    break;

                case 3:
                    System.out.println("👋 Exiting system. Goodbye!");
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

            System.out.print("Do you want to continue? (Y/N): ");
            cont = sc.next().charAt(0);

        } while (cont == 'Y' || cont == 'y');

        System.out.println("Thank you! Program ended.");
        sc.close();
    }
    
}
