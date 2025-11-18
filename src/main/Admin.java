package main;

import config.config;
import java.util.Scanner;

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
            System.out.println("2. Approve Users");
            System.out.println("3. View Products");
            System.out.println("4. Add Product");
            System.out.println("5. Update Inventory");
            System.out.println("6. View Orders");
            System.out.println("7. Logout");
            System.out.println("==============================");
            System.out.print("Enter choice: ");

            while (!sc.hasNextInt()) {
                System.out.println("Invalid input. Please enter a number.");
                sc.next();
                System.out.print("Enter choice: ");
            }
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    viewUsers();
                    break;
                case 2:
                    approveUsers();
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
                    System.out.println("Logging out...");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }

        } while (choice != 7);
    }

    private void viewUsers() {
        String query = "SELECT u_id, u_name, u_email, u_type, u_status FROM tbl_user";
        String[] headers = {"ID", "Name", "Email", "Type", "Status"};
        String[] columns = {"u_id", "u_name", "u_email", "u_type", "u_status"};

        config conf = new config();
        conf.viewRecords(query, headers, columns);
    }

    private void approveUsers() {
        String qry = "SELECT * FROM tbl_user WHERE u_status = 'Pending'";
        config conf = new config();
        conf.viewRecords(qry,
                new String[]{"ID", "Name", "Email", "Type"},
                new String[]{"u_id", "u_name", "u_email", "u_type"});

        System.out.print("Enter User ID to approve (0 to cancel): ");
        while (!sc.hasNextInt()) {
            System.out.println("Invalid input. Enter a valid ID number.");
            sc.next();
            System.out.print("Enter User ID to approve (0 to cancel): ");
        }

        int userId = sc.nextInt();
        sc.nextLine();

        if (userId == 0) {
            System.out.println("Action cancelled.");
            return;
        }

        String updateQry = "UPDATE tbl_user SET u_status = 'Approved' WHERE u_id = ?";
        db.updateRecord(updateQry, userId);

        System.out.println("User ID " + userId + " has been approved!");
    }

    private void viewProducts() {
        String query = "SELECT p_id, p_name, p_quan, p_price FROM tbl_product";
        String[] headers = {"ID", "Name", "Quantity", "Price"};
        String[] columns = {"p_id", "p_name", "p_quan", "p_price"};

        config conf = new config();
        conf.viewRecords(query, headers, columns);
    }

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
        sc.nextLine();

        String qry = "INSERT INTO tbl_product (p_name, p_price, p_quan) VALUES (?, ?, ?)";
        db.addRecord(qry, pname, price, qty);

        System.out.println("Product added successfully.");
    }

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

        String qry = "UPDATE tbl_product SET p_quan = ? WHERE p_id = ?";
        db.updateRecord(qry, qty, pid);

        System.out.println("Inventory updated successfully.");
    }

    private void viewOrders() {
        String query = "SELECT o_id, p_id, u_id, o_quantity, o_total, o_date FROM tbl_order";
        String[] headers = {"Order ID", "Product ID", "User ID", "Quantity", "Total", "Date"};
        String[] columns = {"o_id", "p_id", "u_id", "o_quantity", "o_total", "o_date"};

        config conf = new config();
        conf.viewRecords(query, headers, columns);
    }
}
