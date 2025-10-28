package main;

import config.config;
import java.util.*;

public class Cashier {

    Scanner sc = new Scanner(System.in);
    config db = new config();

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
                    createOrder(userId);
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
                    System.out.println("👋 Logging out...");
                    break;
                default:
                    System.out.println("⚠️ Invalid choice. Try again.");
                    break;
            }

        } while (choice != 6);
    }

    // ✅ Show all products (aligned display)
    private void viewProducts() {
        String qry = "SELECT * FROM tbl_product";
        List<Map<String, Object>> products = db.fetchRecords(qry);

        if (products.isEmpty()) {
            System.out.println("\n⚠️ No products found in inventory!");
            return;
        }

        System.out.println("\n--- PRODUCT LIST ---");
        System.out.printf("%-5s %-20s %-10s %-10s%n", "ID", "Name", "Quantity", "Price");
        System.out.println("------------------------------------------------------");

        for (Map<String, Object> p : products) {
            System.out.printf("%-5s %-20s %-10s ₱%-10s%n",
                    p.get("s_pid"),
                    p.get("s_name"),
                    p.get("s_quan"),
                    p.get("s_price"));
        }
    }

    // ✅ Create new order
    private void createOrder(int userId) {
        try {
            System.out.print("Enter Product ID: ");
            int pid = sc.nextInt();
            System.out.print("Enter Quantity: ");
            int qty = sc.nextInt();

            String prodQry = "SELECT * FROM tbl_product WHERE s_pid = ?";
            List<Map<String, Object>> product = db.fetchRecords(prodQry, pid);

            if (product.isEmpty()) {
                System.out.println("❌ Product not found!");
                return;
            }

            Map<String, Object> p = product.get(0);
            String name = p.get("s_name").toString();
            int stock = Integer.parseInt(p.get("s_quan").toString());
            double price = Double.parseDouble(p.get("s_price").toString());

            if (qty > stock) {
                System.out.println("⚠️ Not enough stock! Available: " + stock);
                return;
            }

            double total = price * qty;

            System.out.println("\n🧾 ORDER SUMMARY");
            System.out.println("Product: " + name);
            System.out.println("Quantity: " + qty);
            System.out.println("Unit Price: ₱" + price);
            System.out.println("Total: ₱" + total);

            System.out.print("Confirm Order? (Y/N): ");
            char confirm = sc.next().charAt(0);
            if (confirm != 'Y' && confirm != 'y') {
                System.out.println("❌ Order cancelled.");
                return;
            }

            String orderQry = "INSERT INTO tbl_order (p_id, u_id, o_quantity, o_total, o_date) VALUES (?, ?, ?, ?, datetime('now'))";
            db.addRecord(orderQry, pid, userId, qty, total);

            String updateStock = "UPDATE tbl_product SET s_quan = s_quan - ? WHERE s_pid = ?";
            db.updateRecord(updateStock, qty, pid);

            System.out.println("✅ Order placed successfully!");
            System.out.println("🧾 Receipt: " + name + " x" + qty + " = ₱" + total);

        } catch (InputMismatchException e) {
            System.out.println("⚠️ Invalid input. Please enter numbers only.");
            sc.nextLine(); // clear scanner buffer
        }
    }

    // ✅ View cashier’s own orders
    private void viewOrders(int userId) {
        String qry = "SELECT o.o_id, p.s_name, o.o_quantity, o.o_total, o.o_date " +
                     "FROM tbl_order o JOIN tbl_product p ON o.p_id = p.s_pid WHERE o.u_id = ?";
        List<Map<String, Object>> orders = db.fetchRecords(qry, userId);

        if (orders.isEmpty()) {
            System.out.println("\n📭 No orders found.");
            return;
        }

        System.out.println("\n--- YOUR ORDERS ---");
        for (Map<String, Object> o : orders) {
            System.out.println("Order ID: " + o.get("o_id") +
                    " | Product: " + o.get("s_name") +
                    " | Quantity: " + o.get("o_quantity") +
                    " | Total: ₱" + o.get("o_total") +
                    " | Date: " + o.get("o_date"));
        }
    }

    // ✅ Cancel an order (and restore stock)
    private void cancelOrder(int userId) {
        System.out.print("Enter Order ID to cancel: ");
        int oid = sc.nextInt();

        String checkQry = "SELECT * FROM tbl_order WHERE o_id = ? AND u_id = ?";
        List<Map<String, Object>> result = db.fetchRecords(checkQry, oid, userId);

        if (result.isEmpty()) {
            System.out.println("❌ Order not found or not yours!");
            return;
        }

        int pid = Integer.parseInt(result.get(0).get("p_id").toString());
        int qty = Integer.parseInt(result.get(0).get("o_quantity").toString());

        String deleteQry = "DELETE FROM tbl_order WHERE o_id = ?";
        db.updateRecord(deleteQry, oid);

        String restoreStock = "UPDATE tbl_product SET s_quan = s_quan + ? WHERE s_pid = ?";
        db.updateRecord(restoreStock, qty, pid);

        System.out.println("✅ Order cancelled and stock restored!");
    }

    // ✅ View total sales by this cashier
    private void viewTotalSales(int userId) {
        String qry = "SELECT SUM(o_total) AS total_sales FROM tbl_order WHERE u_id = ?";
        List<Map<String, Object>> result = db.fetchRecords(qry, userId);

        double total = 0;
        if (!result.isEmpty() && result.get(0).get("total_sales") != null) {
            total = Double.parseDouble(result.get(0).get("total_sales").toString());
        }

        System.out.println("\n💰 Total Sales by You: ₱" + total);
    }
}
