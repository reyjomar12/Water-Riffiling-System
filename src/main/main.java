package main;

import config.config;
import java.util.Scanner;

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
            System.out.println("===== WATER REFILLING STATION SYSTEM =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    System.out.print("Enter Email: ");
                    String em = sc.next();
                    System.out.print("Enter Password: ");
                    String pas = sc.next();

                    while (true) {
                        String qry = "SELECT * FROM tbl_user WHERE u_email = ? AND u_pass = ?";
                        java.util.List<java.util.Map<String, Object>> result = con.fetchRecords(qry, em, pas);

                        if (result.isEmpty()) {
                            System.out.println("❌ Invalid login credentials!");
                            break;
                        } else {
                            java.util.Map<String, Object> user = result.get(0);
                            String stat = user.get("u_status").toString();
                            String type = user.get("u_type").toString();

                            if (stat.equals("Pending")) {
                                System.out.println("Account is pending. Contact the admin!");
                                break;
                            } else {
                                System.out.println("Login successful! Welcome, " + user.get("u_name"));

                                if (type.equalsIgnoreCase("Admin")) {
                                    System.out.println("=== ADMIN DASHBOARD ===");
                                    System.out.println("1. Approve Accounts");
                                    System.out.println("2. Manage Users (Add/View/Update/Delete)");
                                    int respo = sc.nextInt();

                                    switch (respo) {
                                        case 1:
                                            viewUsers();
                                            System.out.print("Enter ID to approve: ");
                                            int ids = sc.nextInt();

                                            String sql = "UPDATE tbl_user SET u_status = ? WHERE u_id = ?";
                                            con.updateRecord(sql, "Approved", ids);
                                            System.out.println("✅ Account approved!");
                                            break;
                                    }

                                } else if (type.equalsIgnoreCase("Cashier")) {
                                    System.out.println("=== CASHIER DASHBOARD ===");
                                    System.out.println("You can now record sales here!");
                                }
                                break;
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
                        String qry = "SELECT * FROM tbl_user WHERE u_email = ?";
                        java.util.List<java.util.Map<String, Object>> result = con.fetchRecords(qry, email);

                        if (result.isEmpty()) {
                            break;
                        } else {
                            System.out.print("Email already exists, enter another Email: ");
                            email = sc.next();
                        }
                    }

                    System.out.print("Enter Password: ");
                    String pass = sc.next();
                    System.out.print("Enter Type (1 - Admin, 2 - Cashier): ");
                    int type = sc.nextInt();

                    while (type > 2 || type < 1) {
                        System.out.print("Invalid choice! Enter 1 or 2 only: ");
                        type = sc.nextInt();
                    }

                    String tp = (type == 1) ? "Admin" : "Cashier";

                    String sql = "INSERT INTO tbl_user (u_name, u_email, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?)";
                    con.addRecord(sql, name, email, tp, "Pending", pass);

                    System.out.println("✅ Registration complete! Wait for admin approval.");
                    break;

                case 3:
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

            System.out.print("Do you want to continue? (Y/N): ");
            cont = sc.next().charAt(0);

        } while (cont == 'Y' || cont == 'y');

        System.out.println("Thank you! Program ended.");
    }
}
