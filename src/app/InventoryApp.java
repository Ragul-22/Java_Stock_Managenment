package app;

import model.StockManager;
import model.UserManager;
import model.Stock;
import model.User;
import java.util.Optional;
import java.util.Scanner;

public class InventoryApp {
    private final StockManager stockManager = new StockManager();
    private final UserManager userManager = new UserManager();
    private final Scanner scanner = new Scanner(System.in);
    private User currentUser = null;

    public static void main(String[] args) {
        InventoryApp app = new InventoryApp();
        app.bootstrap();
        app.run();
    }

    private void bootstrap() {
        // Add sample data
        stockManager.addStock("Laptop", "Electronics", 10, 999.99, 2);
        stockManager.addStock("Desk", "Furniture", 8, 299.99, 2);
        stockManager.addStock("Notebook", "Stationery", 50, 5.99, 20);
    }

    private void run() {
        while (true) {
            if (currentUser == null) {
                showLoginMenu();
            } else if (currentUser.isAdmin()) {
                showAdminMenu();
            } else {
                showEmployeeMenu();
            }
        }
    }

    private void showLoginMenu() {
        System.out.println("\n=== Inventory Management ===");
        System.out.println("1) Login");
        System.out.println("2) Register");
        System.out.println("0) Exit");
        System.out.print("Choose: ");
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1": handleLogin(); break;
            case "2": handleRegister(); break;
            case "0": System.exit(0); break;
            default: System.out.println("Invalid choice");
        }
    }

    private void handleLogin() {
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();
        if (userManager.authenticateUser(username, password)) {
            currentUser = userManager.loginUser(username, password);
            System.out.println("Welcome, " + currentUser.getFullName());
        } else {
            System.out.println("Login failed");
        }
    }

    private void handleRegister() {
        System.out.print("Desired username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();
        System.out.print("Full name: ");
        String fullName = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        boolean success = userManager.addUser(username, password, fullName, email, User.UserRole.EMPLOYEE);
        if (success) System.out.println("Registration successful. Please login."); else System.out.println("Username exists.");
    }

    private void showAdminMenu() {
        System.out.println("\n--- Admin Menu ---");
        System.out.println("1) List Stocks");
        System.out.println("2) Add Stock");
        System.out.println("3) Remove Stock");
        System.out.println("4) Low Stock Report");
        System.out.println("5) Logout");
        System.out.print("Choose: ");
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1": listStocks(); break;
            case "2": addStock(); break;
            case "3": removeStock(); break;
            case "4": lowStockReport(); break;
            case "5": logout(); break;
            default: System.out.println("Invalid choice");
        }
    }

    private void showEmployeeMenu() {
        System.out.println("\n--- Employee Menu ---");
        System.out.println("1) List Stocks");
        System.out.println("2) Search Stock");
        System.out.println("3) Logout");
        System.out.print("Choose: ");
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1": listStocks(); break;
            case "2": searchStock(); break;
            case "3": logout(); break;
            default: System.out.println("Invalid choice");
        }
    }

    private void listStocks() {
        System.out.println("\nID | Name | Category | Qty | Price");
        for (Stock s : stockManager.getStocks()) {
            System.out.printf("%d | %s | %s | %d | $%.2f%n", s.getId(), s.getName(), s.getCategory(), s.getQuantity(), s.getPrice());
        }
    }

    private void addStock() {
        System.out.print("Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Category: ");
        String category = scanner.nextLine().trim();
        System.out.print("Quantity: ");
        int qty = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Price: ");
        double price = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Reorder level: ");
        int reorder = Integer.parseInt(scanner.nextLine().trim());
        stockManager.addStock(name, category, qty, price, reorder);
        System.out.println("Stock added.");
    }

    private void removeStock() {
        System.out.print("Stock ID to remove: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        stockManager.removeStock(id);
        System.out.println("Stock removed (soft delete not implemented).");
    }

    private void lowStockReport() {
        System.out.println("\nLow stock items:");
        for (Stock s : stockManager.getLowStockItems()) {
            System.out.printf("%d | %s | Qty: %d | Reorder: %d%n", s.getId(), s.getName(), s.getQuantity(), s.getReorderLevel());
        }
    }

    private void searchStock() {
        System.out.print("Search query: ");
        String q = scanner.nextLine().trim();
        for (Stock s : stockManager.searchStocksByName(q)) {
            System.out.printf("%d | %s | %s | %d | $%.2f%n", s.getId(), s.getName(), s.getCategory(), s.getQuantity(), s.getPrice());
        }
    }

    private void logout() {
        currentUser = null;
        System.out.println("Logged out.");
    }
}