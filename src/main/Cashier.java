package main;

import config.config;
import java.util.*;

public class Cashier {

    private Scanner sc = new Scanner(System.in);
    private config db = new config();

    public void cashier(int userId) {
        int choice;

        do {
            System.out.println("\n=== CASHIER MENU ===");
            System.out.println("1. View Products");
            System.out.println("2. Create Order");
            System.out.println("3. View My Orders");
            System.out.println("4. Cancel an Order");
            System.out.println("5. View My Total Sales");
            System.out.println("6. Logout");
            System.out.print("Enter choice: ");

            while (!sc.hasNextInt()) {
                System.out.println("Invalid input. Please enter a number only.");
                sc.next();
            }
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    viewProducts();
                    break;
                case 2:
                    createOrderSession(userId);
                    break;
                case 3:
                    viewOrders(userId);
                    break;
                case 4:
                    cancelOrder(userId);
                    break;
                case 5:
                    viewTotalSales(userId);
                    break;
                case 6:
                    System.out.println("Logging out...");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }

        } while (choice != 6);
    }

    private void viewProducts() {
        String query = "SELECT p_id, p_name, p_quan, p_price FROM tbl_product";
        String[] headers = {"ID", "Name", "Quantity", "Price"};
        String[] columns = {"p_id", "p_name", "p_quan", "p_price"};

        db.viewRecords(query, headers, columns);
    }

    private void createOrderSession(int userId) {
        System.out.println("\n=== CREATE ORDER SESSION ===");

        boolean continueOrdering = true;

        while (continueOrdering) {
            System.out.println("\nAVAILABLE PRODUCTS");
            viewProducts();

            createSingleOrder(userId);

            System.out.print("\nAdd another item? (Y/N): ");
            char again = sc.next().charAt(0);

            if (again != 'Y' && again != 'y') {
                continueOrdering = false;
            }
        }

        System.out.println("\nOrder session completed!");
    }

    private void createSingleOrder(int userId) {
        try {
            System.out.print("\nEnter Product ID: ");
            int pid = sc.nextInt();
            System.out.print("Enter Quantity: ");
            int qty = sc.nextInt();

            String prodQry = "SELECT * FROM tbl_product WHERE p_id = " + pid;
            List<Map<String, Object>> product = db.fetchRecords(prodQry);

            if (product.isEmpty()) {
                System.out.println("Product not found!");
                return;
            }

            Map<String, Object> p = product.get(0);
            String name = p.get("p_name").toString();
            int stock = Integer.parseInt(p.get("p_quan").toString());
            double price = Double.parseDouble(p.get("p_price").toString());

            if (qty > stock) {
                System.out.println("Not enough stock! Available: " + stock);
                return;
            }

            double total = price * qty;

            System.out.println("\nITEM SUMMARY");
            System.out.println("Product: " + name);
            System.out.println("Quantity: " + qty);
            System.out.println("Total: ₱" + total);

            System.out.print("Confirm this item? (Y/N): ");
            char confirm = sc.next().charAt(0);
            if (confirm != 'Y' && confirm != 'y') {
                System.out.println("Item cancelled.");
                return;
            }

            String orderQry = "INSERT INTO tbl_order (p_id, u_id, o_quantity, o_total, o_date) " +
                    "VALUES (" + pid + ", " + userId + ", " + qty + ", " + total + ", datetime('now'))";
            db.addRecord(orderQry);

            String updateStock = "UPDATE tbl_product SET p_quan = p_quan - " + qty + " WHERE p_id = " + pid;
            db.updateRecord(updateStock);

            System.out.println("Item order added.");

        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Numbers only.");
            sc.nextLine();
        }
    }

    private void viewOrders(int userId) {
        String query = "SELECT o.o_id, p.p_name, o.o_quantity, o.o_total, o.o_date " +
                "FROM tbl_order o JOIN tbl_product p ON o.p_id = p.p_id " +
                "WHERE o.u_id = " + userId;
        String[] headers = {"Order ID", "Product", "Quantity", "Total", "Date"};
        String[] columns = {"o_id", "p_name", "o_quantity", "o_total", "o_date"};

        db.viewRecords(query, headers, columns);
    }

    private void cancelOrder(int userId) {
        System.out.print("Enter Order ID to cancel: ");
        int oid = sc.nextInt();

        String checkQry = "SELECT * FROM tbl_order WHERE o_id = " + oid + " AND u_id = " + userId;
        List<Map<String, Object>> result = db.fetchRecords(checkQry);

        if (result.isEmpty()) {
            System.out.println("Order not found or not yours!");
            return;
        }

        int pid = Integer.parseInt(result.get(0).get("p_id").toString());
        int qty = Integer.parseInt(result.get(0).get("o_quantity").toString());

        db.updateRecord("DELETE FROM tbl_order WHERE o_id = " + oid);
        db.updateRecord("UPDATE tbl_product SET p_quan = p_quan + " + qty + " WHERE p_id = " + pid);

        System.out.println("Order cancelled and stock restored.");
    }

    private void viewTotalSales(int userId) {
        String qry = "SELECT SUM(o_total) AS total_sales FROM tbl_order WHERE u_id = " + userId;
        List<Map<String, Object>> result = db.fetchRecords(qry);

        double total = 0;
        if (!result.isEmpty() && result.get(0).get("total_sales") != null) {
            total = Double.parseDouble(result.get(0).get("total_sales").toString());
        }

        System.out.println("\nYour Total Sales: ₱" + total);
    }
}
