package main;

import config.config;
import java.util.*;

public class Admin {

    private Scanner sc = new Scanner(System.in);
    private config db = new config();

    public void admin() {
        int choice;

        do {
            System.out.println("\n==============================");
            System.out.println("         ADMIN MENU");
            System.out.println("==============================");
            System.out.println("1. View Users");
            System.out.println("2. Approve Users"); // 👈 NEW OPTION
            System.out.println("3. View Products");
            System.out.println("4. Add Product");
            System.out.println("5. Update Inventory");
            System.out.println("6. View Orders");
            System.out.println("7. Logout");
            System.out.println("==============================");
            System.out.print("Enter choice: ");

            while (!sc.hasNextInt()) {
                System.out.println("❌ Invalid input. Please enter a number.");
                sc.next();
                System.out.print("Enter choice: ");
            }
            choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    viewUsers();
                    break;
                case 2:
                    approveUsers(); // 👈 NEW METHOD
                    break;
                case 3:
                    viewProducts();
                    break;
                case 4:
                    addProduct();
                    break;
                case 5:
                    updateInventory();
                    break;
                case 6:
                    viewOrders();
                    break;
                case 7:
                    System.out.println("👋 Logging out...");
                    break;
                default:
                    System.out.println("⚠️ Invalid choice. Try again.");
            }

        } while (choice != 7);
    }

    // ========================
    // 1️⃣ View Users
    // ========================
    private void viewUsers() {
        String qry = "SELECT * FROM tbl_user";
        List<Map<String, Object>> users = db.fetchRecords(qry);

        System.out.println("\n--- USER LIST ---");
        if (users.isEmpty()) {
            System.out.println("No users found.");
        } else {
            for (Map<String, Object> u : users) {
                System.out.printf("ID: %-5s | Name: %-15s | Type: %-10s | Status: %-10s%n",
                        u.get("u_id"), u.get("u_name"), u.get("u_type"), u.get("u_status"));
            }
        }
    }

    // ========================
    // 2️⃣ Approve Users (NEW)
    // ========================
    private void approveUsers() {
        String qry = "SELECT * FROM tbl_user WHERE u_status = 'Pending'";
        List<Map<String, Object>> pendingUsers = db.fetchRecords(qry);

        System.out.println("\n--- PENDING USERS ---");
        if (pendingUsers.isEmpty()) {
            System.out.println("✅ No pending users to approve.");
            return;
        }

        for (Map<String, Object> u : pendingUsers) {
            System.out.printf("ID: %-5s | Name: %-15s | Email: %-20s | Type: %-10s%n",
                    u.get("u_id"), u.get("u_name"), u.get("u_email"), u.get("u_type"));
        }

        System.out.print("\nEnter User ID to approve (0 to cancel): ");
        while (!sc.hasNextInt()) {
            System.out.println("Invalid input. Enter a valid ID number.");
            sc.next();
            System.out.print("Enter User ID to approve (0 to cancel): ");
        }

        int userId = sc.nextInt();
        sc.nextLine();

        if (userId == 0) {
            System.out.println("❌ Action cancelled.");
            return;
        }

        String updateQry = "UPDATE tbl_user SET u_status = 'Approved' WHERE u_id = ?";
        db.updateRecord(updateQry, userId);

        System.out.println("✅ User ID " + userId + " has been approved!");
    }

    // ========================
    // 3️⃣ View Products
    // ========================
    private void viewProducts() {
        String qry = "SELECT * FROM tbl_product";
        List<Map<String, Object>> products = db.fetchRecords(qry);

        System.out.println("\n--- PRODUCT LIST ---");
        if (products.isEmpty()) {
            System.out.println("No products found.");
        } else {
            for (Map<String, Object> p : products) {
                System.out.printf("ID: %-5s | Name: %-15s | Quantity: %-5s | Price: ₱%-8s%n",
                        p.get("s_pid"), p.get("s_name"), p.get("s_quan"), p.get("s_price"));
            }
        }
    }

    // ========================
    // 4️⃣ Add Product
    // ========================
    private void addProduct() {
        System.out.println("\n--- ADD PRODUCT ---");

        System.out.print("Enter product name: ");
        String pname = sc.nextLine();

        System.out.print("Enter product price: ");
        while (!sc.hasNextDouble()) {
            System.out.println("Invalid price. Enter a number only.");
            sc.next();
            System.out.print("Enter product price: ");
        }
        double price = sc.nextDouble();

        System.out.print("Enter quantity: ");
        while (!sc.hasNextInt()) {
            System.out.println("Invalid quantity. Enter an integer only.");
            sc.next();
            System.out.print("Enter quantity: ");
        }
        int qty = sc.nextInt();
        sc.nextLine(); // consume newline

        String qry = "INSERT INTO tbl_product (s_name, s_price, s_quan) VALUES (?, ?, ?)";
        db.addRecord(qry, pname, price, qty);

        System.out.println("✅ Product added successfully.");
    }

    // ========================
    // 5️⃣ Update Inventory
    // ========================
    private void updateInventory() {
        System.out.println("\n--- UPDATE INVENTORY ---");

        System.out.print("Enter Product ID to update: ");
        while (!sc.hasNextInt()) {
            System.out.println("Invalid ID. Enter an integer only.");
            sc.next();
            System.out.print("Enter Product ID: ");
        }
        int pid = sc.nextInt();

        System.out.print("Enter new quantity: ");
        while (!sc.hasNextInt()) {
            System.out.println("Invalid quantity. Enter an integer only.");
            sc.next();
            System.out.print("Enter new quantity: ");
        }
        int qty = sc.nextInt();
        sc.nextLine();

        String qry = "UPDATE tbl_product SET s_quan = ? WHERE s_pid = ?";
        db.updateRecord(qry, qty, pid);

        System.out.println("✅ Inventory updated successfully.");
    }

    // ========================
    // 6️⃣ View Orders
    // ========================
    private void viewOrders() {
        String qry = "SELECT * FROM tbl_order";
        List<Map<String, Object>> orders = db.fetchRecords(qry);

        System.out.println("\n--- ORDER LIST ---");
        if (orders.isEmpty()) {
            System.out.println("No orders found.");
        } else {
            for (Map<String, Object> o : orders) {
                System.out.printf("Order ID: %-5s | Product ID: %-5s | User ID: %-5s | Qty: %-5s | Total: ₱%-8s%n",
                        o.get("o_id"), o.get("p_id"), o.get("u_id"), o.get("o_quantity"), o.get("o_total"));
            }
        }
    }
}
