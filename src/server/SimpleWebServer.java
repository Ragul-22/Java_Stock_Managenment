package server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.SessionManager;
import model.Stock;
import model.StockManager;
import model.User;
import model.UserManager;
import model.Supplier;
import model.SupplierManager;
import model.Transaction;
import model.TransactionManager;
import model.ReportGenerator;

public class SimpleWebServer {
    private static final StockManager stockManager = new StockManager();
    private static final UserManager userManager = new UserManager();
    private static final SessionManager sessionManager = new SessionManager();
    private static final SupplierManager supplierManager = new SupplierManager();
    private static final TransactionManager transactionManager = new TransactionManager();
    private static final ReportGenerator reportGenerator = new ReportGenerator(
        stockManager, transactionManager, supplierManager, userManager);
    
    public static void main(String[] args) throws IOException {
        // Add some sample data with different categories
        stockManager.addStock("Laptop", "Electronics", 10, 999.99, 5);
        stockManager.addStock("Mouse", "Electronics", 2, 25.99, 10); 
        stockManager.addStock("Keyboard", "Electronics", 30, 79.99, 5);
        stockManager.addStock("Office Chair", "Furniture", 15, 199.99, 3);
        stockManager.addStock("Desk", "Furniture", 8, 299.99, 2);
        stockManager.addStock("Notebook", "Stationery", 1, 5.99, 20); 
        stockManager.addStock("Pen Set", "Stationery", 50, 12.99, 10);
        
        HttpServer server = HttpServer.create(new InetSocketAddress(8084), 0);
        server.createContext("/", new StockHandler());
        server.createContext("/login", new StockHandler());
        server.createContext("/register", new StockHandler());
        server.createContext("/logout", new StockHandler());
        server.createContext("/suppliers", new StockHandler());
        server.createContext("/transactions", new StockHandler());
        server.createContext("/reports", new StockHandler());
        server.createContext("/export-csv", new StockHandler());
        server.setExecutor(null);
        
        System.out.println("Starting Enhanced Stock Management Server with Registration & Login...");
        System.out.println("Server running at: http://localhost:8084");
        System.out.println("Features: User Registration, Login, Role-based Access, Stock Management");
        System.out.println("First registered user will be Admin. Subsequent users will be Employees.");
        System.out.println("Bootstrap Admin: admin/admin123 (for emergency access)");
        System.out.println("Press Ctrl+C to stop the server");
        
        server.start();
    }
    
    static class StockHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            
            if (path.equals("/login") || path.equals("/logout") || path.equals("/register")) {
                if ("GET".equals(method)) {
                    handleLoginPage(exchange);
                } else if ("POST".equals(method)) {
                    if (path.equals("/register")) {
                        handleRegistrationPost(exchange);
                    } else {
                        handleLoginPost(exchange);
                    }
                }
                return;
            }
            
            // Check authentication for all other requests
            String sessionId = getSessionIdFromCookies(exchange);
            User currentUser = sessionManager.getCurrentUser(sessionId);
            
            // Handle CSV export
            if (path.equals("/export-csv") && "GET".equals(method)) {
                if (currentUser == null) {
                    redirectToLogin(exchange);
                    return;
                }
                handleCSVExport(exchange, currentUser);
                return;
            }
            
            if (currentUser == null) {
                // Redirect to login page
                redirectToLogin(exchange);
                return;
            }
            
            // Store current user in exchange for use in handlers
            exchange.setAttribute("currentUser", currentUser);
            
            if ("GET".equals(method)) {
                handleGet(exchange);
            } else if ("POST".equals(method)) {
                handlePost(exchange);
            }
        }
        
        private void handleGet(HttpExchange exchange) throws IOException {
            String query = exchange.getRequestURI().getQuery();
            Map<String, String> params = parseQueryParams(query);
            
            String searchTerm = params.get("search");
            String categoryFilter = params.get("category");
            String viewMode = params.get("view");
            User currentUser = (User) exchange.getAttribute("currentUser");
            
            String html = generateHTML(searchTerm, categoryFilter, viewMode, currentUser);
            sendHTMLResponse(exchange, html);
        }
        
        private Map<String, String> parseQueryParams(String query) throws UnsupportedEncodingException {
            Map<String, String> params = new HashMap<>();
            if (query != null) {
                String[] pairs = query.split("&");
                for (String pair : pairs) {
                    String[] keyValue = pair.split("=");
                    if (keyValue.length == 2) {
                        params.put(URLDecoder.decode(keyValue[0], "UTF-8"), 
                                  URLDecoder.decode(keyValue[1], "UTF-8"));
                    }
                }
            }
            return params;
        }
        
        private void handleCSVExport(HttpExchange exchange, User currentUser) throws IOException {
            String query = exchange.getRequestURI().getQuery();
            Map<String, String> params = parseQueryParams(query);
            String type = params.get("type");
            
            String csvContent = "";
            String filename = "report.csv";
            
            if ("inventory".equals(type)) {
                csvContent = reportGenerator.generateInventoryCSV();
                filename = "inventory_report.csv";
            } else if ("analytics".equals(type)) {
                csvContent = reportGenerator.generateInventoryAnalyticsCSV();
                filename = "analytics_report.csv";
            } else {
                // Default to inventory
                csvContent = reportGenerator.generateInventoryCSV();
                filename = "inventory_report.csv";
            }
            
            // Set headers for CSV download
            exchange.getResponseHeaders().set("Content-Type", "text/csv");
            exchange.getResponseHeaders().set("Content-Disposition", "attachment; filename=\"" + filename + "\"");
            
            byte[] response = csvContent.getBytes("UTF-8");
            exchange.sendResponseHeaders(200, response.length);
            OutputStream os = exchange.getResponseBody();
            os.write(response);
            os.close();
        }
        
        private void handlePost(HttpExchange exchange) throws IOException {
            String body = readRequestBody(exchange);
            Map<String, String> params = parseParams(body);
            
            User currentUser = (User) exchange.getAttribute("currentUser");
            
            String action = params.get("action");
            switch (action) {
                case "add":
                    // Only admins can add stock
                    if (currentUser.isAdmin()) {
                        String name = params.get("name");
                        String category = params.get("category");
                        int quantity = Integer.parseInt(params.get("quantity"));
                        double price = Double.parseDouble(params.get("price"));
                        int reorderLevel = Integer.parseInt(params.get("reorderLevel"));
                        stockManager.addStock(name, category, quantity, price, reorderLevel);
                    }
                    break;
                case "remove":
                    // Only admins can remove stock
                    if (currentUser.isAdmin()) {
                        int id = Integer.parseInt(params.get("id"));
                        stockManager.removeStock(id);
                    }
                    break;
                case "updateQuantity":
                    // Both admin and employees can update quantities
                    int id = Integer.parseInt(params.get("id"));
                    int newQuantity = Integer.parseInt(params.get("newQuantity"));
                    stockManager.updateStockQuantity(id, newQuantity);
                    break;
                case "updatePrice":
                    // Only admins can update prices
                    if (currentUser.isAdmin()) {
                        int priceId = Integer.parseInt(params.get("id"));
                        double newPrice = Double.parseDouble(params.get("newPrice"));
                        stockManager.updateStockPrice(priceId, newPrice);
                    }
                    break;
                case "addUser":
                    // Only admins can add users
                    if (currentUser.isAdmin()) {
                        String username = params.get("username");
                        String password = params.get("password");
                        String fullName = params.get("fullName");
                        String email = params.get("email");
                        User.UserRole role = User.UserRole.valueOf(params.get("role"));
                        userManager.addUser(username, password, fullName, email, role);
                    }
                    break;
                case "add_supplier":
                    // Only admins can add suppliers
                    if (currentUser.isAdmin()) {
                        String supplierName = params.get("name");
                        String contact = params.get("contact");
                        String supplierEmail = params.get("email");
                        String phone = params.get("phone");
                        supplierManager.addSupplier(supplierName, contact, supplierEmail, phone);
                    }
                    break;
                case "logout":
                    String sessionId = getSessionIdFromCookies(exchange);
                    if (sessionId != null) {
                        sessionManager.invalidateSession(sessionId);
                    }
                    redirectToLogin(exchange);
                    return;
            }
            
            // Redirect to GET
            exchange.getResponseHeaders().set("Location", "/");
            exchange.sendResponseHeaders(302, -1);
        }
        
        private void handleLoginPage(HttpExchange exchange) throws IOException {
            String html = generateLoginHTML();
            sendHTMLResponse(exchange, html);
        }
        
        private void handleLoginPost(HttpExchange exchange) throws IOException {
            String body = readRequestBody(exchange);
            Map<String, String> params = parseParams(body);
            
            String username = params.get("username");
            String password = params.get("password");
            
            User user = userManager.loginUser(username, password);
            if (user != null) {
                String sessionId = sessionManager.createSession(user);
                
                // Set session cookie
                exchange.getResponseHeaders().add("Set-Cookie", 
                    "sessionId=" + sessionId + "; Path=/; Max-Age=1800"); // 30 minutes
                
                // Redirect to main page
                exchange.getResponseHeaders().set("Location", "/");
                exchange.sendResponseHeaders(302, -1);
            } else {
                // Login failed - show login page with error
                String html = generateLoginHTML("Invalid username or password");
                sendHTMLResponse(exchange, html);
            }
        }
        
        private void handleRegistrationPost(HttpExchange exchange) throws IOException {
            String body = readRequestBody(exchange);
            Map<String, String> params = parseParams(body);
            
            String username = params.get("username");
            String password = params.get("password");
            String confirmPassword = params.get("confirmPassword");
            String fullName = params.get("fullName");
            String email = params.get("email");
            
            // Validation
            if (username == null || username.trim().isEmpty()) {
                String html = generateLoginHTML("Username is required");
                sendHTMLResponse(exchange, html);
                return;
            }
            
            if (password == null || password.length() < 6) {
                String html = generateLoginHTML("Password must be at least 6 characters long");
                sendHTMLResponse(exchange, html);
                return;
            }
            
            if (!password.equals(confirmPassword)) {
                String html = generateLoginHTML("Passwords do not match");
                sendHTMLResponse(exchange, html);
                return;
            }
            
            if (fullName == null || fullName.trim().isEmpty()) {
                String html = generateLoginHTML("Full name is required");
                sendHTMLResponse(exchange, html);
                return;
            }
            
            if (email == null || !email.contains("@")) {
                String html = generateLoginHTML("Valid email is required");
                sendHTMLResponse(exchange, html);
                return;
            }
            
            // Check if username already exists
            if (userManager.findUserByUsername(username).isPresent()) {
                String html = generateLoginHTML("Username already exists. Please choose a different username.");
                sendHTMLResponse(exchange, html);
                return;
            }
            
            // Register user - first user will be admin, others will be employees
            User.UserRole role = User.UserRole.EMPLOYEE;
            if (userManager.getAllUsers().size() <= 1) { // Only default admin exists
                role = User.UserRole.ADMIN;
            }
            boolean success = userManager.addUser(username, password, fullName, email, role);
            
            if (success) {
                // Registration successful - show login page with success message
                String html = generateLoginHTML("Registration successful! Please login with your new account.", "success");
                sendHTMLResponse(exchange, html);
            } else {
                // Registration failed
                String html = generateLoginHTML("Registration failed. Please try again.");
                sendHTMLResponse(exchange, html);
            }
        }
        
        private void redirectToLogin(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().set("Location", "/login");
            exchange.sendResponseHeaders(302, -1);
        }
        
        private String getSessionIdFromCookies(HttpExchange exchange) {
            String cookieHeader = exchange.getRequestHeaders().getFirst("Cookie");
            if (cookieHeader != null) {
                String[] cookies = cookieHeader.split(";");
                for (String cookie : cookies) {
                    String[] parts = cookie.trim().split("=");
                    if (parts.length == 2 && "sessionId".equals(parts[0])) {
                        return parts[1];
                    }
                }
            }
            return null;
        }
        
        private void sendHTMLResponse(HttpExchange exchange, String html) throws IOException {
            exchange.getResponseHeaders().set("Content-Type", "text/html");
            exchange.sendResponseHeaders(200, html.getBytes().length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(html.getBytes());
            }
        }
        
        private String readRequestBody(HttpExchange exchange) throws IOException {
            InputStream is = exchange.getRequestBody();
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            StringBuilder body = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line);
            }
            return body.toString();
        }
        
        private Map<String, String> parseParams(String body) throws UnsupportedEncodingException {
            Map<String, String> params = new HashMap<>();
            String[] pairs = body.split("&");
            for (String pair : pairs) {
                String[] keyValue = pair.split("=");
                if (keyValue.length == 2) {
                    params.put(URLDecoder.decode(keyValue[0], "UTF-8"), 
                              URLDecoder.decode(keyValue[1], "UTF-8"));
                }
            }
            return params;
        }
        
        private String generateHTML(String searchTerm, String categoryFilter, String viewMode) {
            return generateHTML(searchTerm, categoryFilter, viewMode, null);
        }
        
        private String generateHTML(String searchTerm, String categoryFilter, String viewMode, User currentUser) {
            StringBuilder html = new StringBuilder();
            html.append("<!DOCTYPE html><html><head>");
            html.append("<title>Enhanced Stock Management System</title>");
            html.append("<style>");
            html.append("body { font-family: Arial, sans-serif; margin: 20px; background-color: #f5f5f5; }");
            html.append(".container { max-width: 1400px; margin: 0 auto; background-color: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }");
            html.append("table { border-collapse: collapse; width: 100%; margin-top: 20px; }");
            html.append("th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }");
            html.append("th { background-color: #f2f2f2; font-weight: bold; }");
            html.append("form { margin: 10px 0; }");
            html.append("input, button, select { margin: 5px; padding: 8px; border: 1px solid #ddd; border-radius: 4px; }");
            html.append("button { background-color: #007cba; color: white; cursor: pointer; }");
            html.append("button:hover { background-color: #005a8a; }");
            html.append(".stats-container { display: flex; gap: 20px; margin: 20px 0; }");
            html.append(".stat-card { background-color: #f8f9fa; padding: 15px; border-radius: 6px; flex: 1; text-align: center; }");
            html.append(".stat-number { font-size: 24px; font-weight: bold; color: #007cba; }");
            html.append(".stat-label { font-size: 14px; color: #666; }");
            html.append(".low-stock { background-color: #ffebee; }");
            html.append(".search-container { background-color: #f8f9fa; padding: 15px; border-radius: 6px; margin: 20px 0; }");
            html.append(".update-form { display: inline-block; margin: 2px; }");
            html.append(".update-input { width: 60px; }");
            html.append(".alert { background-color: #fff3cd; border: 1px solid #ffeaa7; color: #856404; padding: 10px; border-radius: 4px; margin: 10px 0; }");
            html.append("</style>");
            html.append("</head><body>");
            
            html.append("<div class='container'>");
            html.append("<h1>Enhanced Stock Management System</h1>");
            
            if (currentUser != null) {
                generateUserHeader(html, currentUser);
            }
            
            generateDashboard(html);
            generateSearchAndFilters(html, searchTerm, categoryFilter);
            
            if (currentUser != null && currentUser.isAdmin()) {
                generateAddStockForm(html);
            }
            
            switch (viewMode == null ? "inventory" : viewMode) {
                case "reports":
                    generateReportsView(html);
                    break;
                case "suppliers":
                    generateSuppliersView(html, currentUser);
                    break;
                case "transactions":
                    generateTransactionsView(html, currentUser);
                    break;
                case "lowstock":
                    generateLowStockView(html);
                    break;
                case "users":
                    if (currentUser != null && currentUser.isAdmin()) {
                        generateUsersView(html);
                    } else {
                        generateInventoryTable(html, searchTerm, categoryFilter, currentUser);
                    }
                    break;
                default:
                    generateInventoryTable(html, searchTerm, categoryFilter, currentUser);
                    break;
            }
            
            html.append("</div>");
            html.append("</body></html>");
            
            return html.toString();
        }
        
        private void generateDashboard(StringBuilder html) {
            StockManager.InventoryStats stats = stockManager.getInventoryStats();
            
            if (stats.getLowStockItems() > 0) {
                html.append("<div class='alert'>WARNING: ").append(stats.getLowStockItems())
                    .append(" items are running low on stock!</div>");
            }
            
            html.append("<div class='stats-container'>");
            
            html.append("<div class='stat-card'>");
            html.append("<div class='stat-number'>").append(stats.getTotalItems()).append("</div>");
            html.append("<div class='stat-label'>Total Items</div>");
            html.append("</div>");
            
            html.append("<div class='stat-card'>");
            html.append("<div class='stat-number'>").append(stats.getTotalQuantity()).append("</div>");
            html.append("<div class='stat-label'>Total Quantity</div>");
            html.append("</div>");
            
            html.append("<div class='stat-card'>");
            html.append("<div class='stat-number'>$").append(String.format("%.2f", stats.getTotalValue())).append("</div>");
            html.append("<div class='stat-label'>Total Value</div>");
            html.append("</div>");
            
            html.append("<div class='stat-card'>");
            html.append("<div class='stat-number' style='color: #dc3545;'>").append(stats.getLowStockItems()).append("</div>");
            html.append("<div class='stat-label'>Low Stock Items</div>");
            html.append("</div>");
            
            html.append("<div class='stat-card'>");
            html.append("<div class='stat-number'>").append(supplierManager.getActiveSuppliers().size()).append("</div>");
            html.append("<div class='stat-label'>Active Suppliers</div>");
            html.append("</div>");
            
            html.append("<div class='stat-card'>");
            html.append("<div class='stat-number'>").append(transactionManager.getTransactionCount()).append("</div>");
            html.append("<div class='stat-label'>Transactions</div>");
            html.append("</div>");
            
            html.append("</div>");
        }
        
        private void generateSearchAndFilters(StringBuilder html, String searchTerm, String categoryFilter) {
            html.append("<div class='search-container'>");
            html.append("<h3>Search & Filter</h3>");
            
            html.append("<form method='get' action='/' style='display: inline-block; margin-right: 20px;'>");
            html.append("<input type='text' name='search' placeholder='Search by name...' value='")
                .append(searchTerm != null ? searchTerm : "").append("' />");
            html.append("<button type='submit'>Search</button>");
            html.append("</form>");
            
            html.append("<form method='get' action='/' style='display: inline-block; margin-right: 20px;'>");
            html.append("<select name='category' onchange='this.form.submit()'>");
            for (String category : stockManager.getAllCategories()) {
                String selected = category.equals(categoryFilter) ? " selected" : "";
                html.append("<option value='").append(category).append("'").append(selected).append(">")
                    .append(category).append("</option>");
            }
            html.append("</select>");
            html.append("</form>");
            
            html.append("<a href='/?view=reports'><button type='button'>Reports</button></a>");
            html.append("<a href='/?view=suppliers'><button type='button'>Suppliers</button></a>");
            html.append("<a href='/?view=transactions'><button type='button'>Transactions</button></a>");
            html.append("<a href='/?view=lowstock'><button type='button'>Low Stock</button></a>");
            html.append("<a href='/'><button type='button'>All Items</button></a>");
            
            html.append("</div>");
        }
        
        private void generateAddStockForm(StringBuilder html) {
            html.append("<h2>Add New Stock Item</h2>");
            html.append("<form method='post' action='/' style='background-color: #f8f9fa; padding: 15px; border-radius: 6px;'>");
            html.append("<input type='hidden' name='action' value='add' />");
            
            html.append("<label>Name: <input type='text' name='name' required style='width: 150px;' /></label>");
            html.append("<label>Category: <input type='text' name='category' placeholder='e.g., Electronics' required style='width: 120px;' /></label>");
            html.append("<label>Quantity: <input type='number' name='quantity' required style='width: 80px;' /></label>");
            html.append("<label>Price ($): <input type='number' step='0.01' name='price' required style='width: 80px;' /></label>");
            html.append("<label>Reorder Level: <input type='number' name='reorderLevel' value='5' required style='width: 80px;' /></label>");
            html.append("<button type='submit'>Add Stock</button>");
            
            html.append("</form>");
        }
        
        private void generateInventoryTable(StringBuilder html, String searchTerm, String categoryFilter) {
            generateInventoryTable(html, searchTerm, categoryFilter, null);
        }
        
        private void generateInventoryTable(StringBuilder html, String searchTerm, String categoryFilter, User currentUser) {
            List<Stock> displayStocks = stockManager.getStocks();
            
            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                displayStocks = stockManager.searchStocksByName(searchTerm);
            }
            
            if (categoryFilter != null && !categoryFilter.equals("All")) {
                displayStocks = stockManager.getStocksByCategory(categoryFilter);
            }
            
            html.append("<h2>Current Inventory (").append(displayStocks.size()).append(" items)</h2>");
            html.append("<table>");
            html.append("<tr><th>ID</th><th>Name</th><th>Category</th><th>Quantity</th><th>Price ($)</th>");
            html.append("<th>Reorder Level</th><th>Total Value ($)</th><th>Last Updated</th><th>Actions</th></tr>");
            
            double totalInventoryValue = 0;
            for (Stock stock : displayStocks) {
                double totalValue = stock.getTotalValue();
                totalInventoryValue += totalValue;
                
                String rowClass = stock.isLowStock() ? " class='low-stock'" : "";
                html.append("<tr").append(rowClass).append(">");
                html.append("<td>").append(stock.getId()).append("</td>");
                html.append("<td>").append(stock.getName());
                if (stock.isLowStock()) html.append(" [LOW STOCK]");
                html.append("</td>");
                html.append("<td>").append(stock.getCategory()).append("</td>");
                html.append("<td>").append(stock.getQuantity()).append("</td>");
                html.append("<td>$").append(String.format("%.2f", stock.getPrice())).append("</td>");
                html.append("<td>").append(stock.getReorderLevel()).append("</td>");
                html.append("<td>$").append(String.format("%.2f", totalValue)).append("</td>");
                html.append("<td>").append(stock.getFormattedLastUpdated()).append("</td>");
                html.append("<td>");
                
                // Update quantity form
                html.append("<form method='post' action='/' class='update-form'>");
                html.append("<input type='hidden' name='action' value='updateQuantity' />");
                html.append("<input type='hidden' name='id' value='").append(stock.getId()).append("' />");
                html.append("<input type='number' name='newQuantity' value='").append(stock.getQuantity())
                    .append("' class='update-input' />");
                html.append("<button type='submit'>Update Qty</button>");
                html.append("</form>");
                
                // Update price form (admin only)
                if (currentUser != null && currentUser.isAdmin()) {
                    html.append("<form method='post' action='/' class='update-form'>");
                    html.append("<input type='hidden' name='action' value='updatePrice' />");
                    html.append("<input type='hidden' name='id' value='").append(stock.getId()).append("' />");
                    html.append("<input type='number' step='0.01' name='newPrice' value='").append(stock.getPrice())
                        .append("' class='update-input' />");
                    html.append("<button type='submit'>Update Price</button>");
                    html.append("</form>");
                }
                
                // Remove form (admin only)
                if (currentUser != null && currentUser.isAdmin()) {
                    html.append("<form method='post' action='/' class='update-form'>");
                    html.append("<input type='hidden' name='action' value='remove' />");
                    html.append("<input type='hidden' name='id' value='").append(stock.getId()).append("' />");
                    html.append("<button type='submit' onclick='return confirm(\"Are you sure?\")' style='background-color: #dc3545;'>Remove</button>");
                    html.append("</form>");
                }
                
                html.append("</td>");
                html.append("</tr>");
            }
            
            if (!displayStocks.isEmpty()) {
                html.append("<tr style='background-color: #e3f2fd; font-weight: bold;'>");
                html.append("<td colspan='6'>Total Displayed Inventory Value:</td>");
                html.append("<td>$").append(String.format("%.2f", totalInventoryValue)).append("</td>");
                html.append("<td colspan='2'></td>");
                html.append("</tr>");
            } else {
                html.append("<tr><td colspan='9' style='text-align: center; font-style: italic;'>");
                html.append("No stocks found matching your criteria.</td></tr>");
            }
            
            html.append("</table>");
        }
        
        private void generateLowStockView(StringBuilder html) {
            List<Stock> lowStockItems = stockManager.getLowStockItems();
            
            html.append("<h2>Low Stock Alert (").append(lowStockItems.size()).append(" items)</h2>");
            
            if (lowStockItems.isEmpty()) {
                html.append("<div class='alert' style='background-color: #d4edda; border-color: #c3e6cb; color: #155724;'>");
                html.append("Great! No items are currently low on stock.</div>");
                return;
            }
            
            html.append("<table>");
            html.append("<tr><th>Name</th><th>Category</th><th>Current Qty</th><th>Reorder Level</th><th>Deficit</th><th>Value at Risk</th></tr>");
            
            for (Stock stock : lowStockItems) {
                int deficit = stock.getReorderLevel() - stock.getQuantity();
                double valueAtRisk = deficit * stock.getPrice();
                
                html.append("<tr class='low-stock'>");
                html.append("<td>").append(stock.getName()).append("</td>");
                html.append("<td>").append(stock.getCategory()).append("</td>");
                html.append("<td>").append(stock.getQuantity()).append("</td>");
                html.append("<td>").append(stock.getReorderLevel()).append("</td>");
                html.append("<td>").append(deficit).append("</td>");
                html.append("<td>$").append(String.format("%.2f", valueAtRisk)).append("</td>");
                html.append("</tr>");
            }
            
            html.append("</table>");
        }
        
        private void generateReportsView(StringBuilder html) {
            StockManager.InventoryStats stats = stockManager.getInventoryStats();
            
            html.append("<h2>Inventory Reports</h2>");
            html.append("<div style='margin-bottom: 20px;'>");
            html.append("<a href='/export-csv?type=inventory'><button type='button' style='margin-right: 10px;'>Download Inventory CSV</button></a>");
            html.append("<a href='/export-csv?type=analytics'><button type='button'>Download Analytics CSV</button></a>");
            html.append("</div>");
            
            html.append("<h3>Summary Statistics</h3>");
            html.append("<table>");
            html.append("<tr><th>Metric</th><th>Value</th></tr>");
            html.append("<tr><td>Total Items</td><td>").append(stats.getTotalItems()).append("</td></tr>");
            html.append("<tr><td>Total Quantity</td><td>").append(stats.getTotalQuantity()).append("</td></tr>");
            html.append("<tr><td>Total Inventory Value</td><td>$").append(String.format("%.2f", stats.getTotalValue())).append("</td></tr>");
            html.append("<tr><td>Low Stock Items</td><td>").append(stats.getLowStockItems()).append("</td></tr>");
            html.append("<tr><td>Average Item Value</td><td>$").append(String.format("%.2f", stats.getTotalValue() / Math.max(1, stats.getTotalItems()))).append("</td></tr>");
            html.append("</table>");
            
            html.append("<h3>Category Breakdown</h3>");
            html.append("<table>");
            html.append("<tr><th>Category</th><th>Items</th><th>Total Value</th></tr>");
            
            for (String category : stockManager.getAllCategories()) {
                if (!"All".equals(category)) {
                    List<Stock> categoryStocks = stockManager.getStocksByCategory(category);
                    double categoryValue = categoryStocks.stream().mapToDouble(Stock::getTotalValue).sum();
                    
                    html.append("<tr>");
                    html.append("<td>").append(category).append("</td>");
                    html.append("<td>").append(categoryStocks.size()).append("</td>");
                    html.append("<td>$").append(String.format("%.2f", categoryValue)).append("</td>");
                    html.append("</tr>");
                }
            }
            
            html.append("</table>");
        }
        
        private String generateLoginHTML() {
            return generateLoginHTML(null, null);
        }
        
        private String generateLoginHTML(String message) {
            return generateLoginHTML(message, "error");
        }
        
        private String generateLoginHTML(String message, String messageType) {
            StringBuilder html = new StringBuilder();
            html.append("<!DOCTYPE html><html><head>");
            html.append("<title>Stock Management System</title>");
            html.append("<style>");
            html.append("body { font-family: Arial, sans-serif; background-color: #f5f5f5; margin: 0; padding: 0; }");
            html.append(".login-container { max-width: 450px; margin: 80px auto; background-color: white; ");
            html.append("padding: 40px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }");
            html.append("h1 { text-align: center; color: #333; margin-bottom: 30px; }");
            html.append("form { display: flex; flex-direction: column; }");
            html.append("label { margin-bottom: 5px; font-weight: bold; color: #555; }");
            html.append("input[type='text'], input[type='password'], input[type='email'] { padding: 12px; margin-bottom: 20px; ");
            html.append("border: 1px solid #ddd; border-radius: 4px; font-size: 16px; }");
            html.append("button { padding: 12px; background-color: #007cba; color: white; border: none; ");
            html.append("border-radius: 4px; font-size: 16px; cursor: pointer; }");
            html.append("button:hover { background-color: #005a8a; }");
            html.append(".error { color: #dc3545; text-align: center; margin-bottom: 20px; padding: 10px; ");
            html.append("background-color: #f8d7da; border: 1px solid #f5c6cb; border-radius: 4px; }");
            html.append(".success { color: #155724; text-align: center; margin-bottom: 20px; padding: 10px; ");
            html.append("background-color: #d4edda; border: 1px solid #c3e6cb; border-radius: 4px; }");
            html.append("a { text-decoration: none; }");
            html.append("a:hover { text-decoration: underline; }");
            html.append("</style>");
            html.append("</head><body>");
            
            html.append("<div class='login-container'>");
            html.append("<h1>Stock Management System</h1>");
            
            if (message != null) {
                if ("success".equals(messageType)) {
                    html.append("<div class='success'>").append(message).append("</div>");
                } else {
                    html.append("<div class='error'>").append(message).append("</div>");
                }
            }
            
            html.append("<div id='loginForm'>");
            html.append("<form method='post' action='/login'>");
            html.append("<label for='username'>Username:</label>");
            html.append("<input type='text' id='username' name='username' required>");
            html.append("<label for='password'>Password:</label>");
            html.append("<input type='password' id='password' name='password' required>");
            html.append("<button type='submit'>Login</button>");
            html.append("</form>");
            html.append("<p style='text-align: center; margin-top: 20px;'>");
            html.append("Don't have an account? <a href='#' onclick='showRegisterForm()' style='color: #007cba;'>Register here</a>");
            html.append("</p>");
            html.append("</div>");
            
            html.append("<div id='registerForm' style='display: none;'>");
            html.append("<form method='post' action='/register'>");
            html.append("<label for='reg_username'>Username:</label>");
            html.append("<input type='text' id='reg_username' name='username' required>");
            html.append("<label for='reg_password'>Password:</label>");
            html.append("<input type='password' id='reg_password' name='password' required>");
            html.append("<label for='reg_confirmPassword'>Confirm Password:</label>");
            html.append("<input type='password' id='reg_confirmPassword' name='confirmPassword' required>");
            html.append("<label for='reg_fullName'>Full Name:</label>");
            html.append("<input type='text' id='reg_fullName' name='fullName' required>");
            html.append("<label for='reg_email'>Email:</label>");
            html.append("<input type='email' id='reg_email' name='email' required>");
            html.append("<button type='submit'>Register</button>");
            html.append("</form>");
            html.append("<p style='text-align: center; margin-top: 20px;'>");
            html.append("Already have an account? <a href='#' onclick='showLoginForm()' style='color: #007cba;'>Login here</a>");
            html.append("</p>");
            html.append("</div>");
            
            html.append("<script>");
            html.append("function showRegisterForm() {");
            html.append("    document.getElementById('loginForm').style.display = 'none';");
            html.append("    document.getElementById('registerForm').style.display = 'block';");
            html.append("    document.querySelector('h1').textContent = 'Register - Stock Management System';");
            html.append("}");
            html.append("function showLoginForm() {");
            html.append("    document.getElementById('registerForm').style.display = 'none';");
            html.append("    document.getElementById('loginForm').style.display = 'block';");
            html.append("    document.querySelector('h1').textContent = 'Login - Stock Management System';");
            html.append("}");
            html.append("</script>");
            
            html.append("</div>");
            html.append("</body></html>");
            
            return html.toString();
        }
        
        private void generateUserHeader(StringBuilder html, User currentUser) {
            html.append("<div style='background-color: #e3f2fd; padding: 15px; border-radius: 6px; margin-bottom: 20px; ");
            html.append("display: flex; justify-content: space-between; align-items: center;'>");
            
            html.append("<div>");
            html.append("<strong>Welcome, ").append(currentUser.getFullName()).append("</strong><br>");
            html.append("<span style='color: #666; font-size: 14px;'>Role: ").append(currentUser.getRole().getDisplayName());
            html.append(" | Last Login: ").append(currentUser.getFormattedLastLogin()).append("</span>");
            html.append("</div>");
            
            html.append("<div>");
            if (currentUser.isAdmin()) {
                html.append("<a href='/?view=users'><button type='button' style='margin-right: 10px;'>Manage Users</button></a>");
            }
            html.append("<form method='post' action='/' style='display: inline;'>");
            html.append("<input type='hidden' name='action' value='logout' />");
            html.append("<button type='submit' style='background-color: #dc3545;'>Logout</button>");
            html.append("</form>");
            html.append("</div>");
            
            html.append("</div>");
        }
        
        private void generateUsersView(StringBuilder html) {
            html.append("<h2>User Management</h2>");
            
            // Add new user form
            html.append("<h3>Add New User</h3>");
            html.append("<form method='post' action='/' style='background-color: #f8f9fa; padding: 15px; border-radius: 6px; margin-bottom: 20px;'>");
            html.append("<input type='hidden' name='action' value='addUser' />");
            html.append("<label>Username: <input type='text' name='username' required style='width: 120px;' /></label>");
            html.append("<label>Password: <input type='password' name='password' required style='width: 120px;' /></label>");
            html.append("<label>Full Name: <input type='text' name='fullName' required style='width: 150px;' /></label>");
            html.append("<label>Email: <input type='email' name='email' required style='width: 150px;' /></label>");
            html.append("<label>Role: <select name='role' required>");
            html.append("<option value='EMPLOYEE'>Employee</option>");
            html.append("<option value='ADMIN'>Administrator</option>");
            html.append("</select></label>");
            html.append("<button type='submit'>Add User</button>");
            html.append("</form>");
            
            // Users table
            html.append("<h3>Current Users</h3>");
            html.append("<table>");
            html.append("<tr><th>ID</th><th>Username</th><th>Full Name</th><th>Email</th><th>Role</th><th>Created</th><th>Last Login</th><th>Status</th></tr>");
            
            for (User user : userManager.getAllUsers()) {
                if (user.isActive()) {
                    html.append("<tr>");
                    html.append("<td>").append(user.getId()).append("</td>");
                    html.append("<td>").append(user.getUsername()).append("</td>");
                    html.append("<td>").append(user.getFullName()).append("</td>");
                    html.append("<td>").append(user.getEmail()).append("</td>");
                    html.append("<td>").append(user.getRole().getDisplayName()).append("</td>");
                    html.append("<td>").append(user.getFormattedCreatedDate()).append("</td>");
                    html.append("<td>").append(user.getFormattedLastLogin()).append("</td>");
                    html.append("<td>");
                    if (sessionManager.isUserLoggedIn(user.getId())) {
                        html.append("<span style='color: green;'>Online</span>");
                    } else {
                        html.append("<span style='color: gray;'>Offline</span>");
                    }
                    html.append("</td>");
                    html.append("</tr>");
                }
            }
            
            html.append("</table>");
            
            // User statistics
            UserManager.UserStats stats = userManager.getUserStats();
            html.append("<h3>User Statistics</h3>");
            html.append("<div class='stats-container'>");
            html.append("<div class='stat-card'>");
            html.append("<div class='stat-number'>").append(stats.getTotalUsers()).append("</div>");
            html.append("<div class='stat-label'>Total Users</div>");
            html.append("</div>");
            html.append("<div class='stat-card'>");
            html.append("<div class='stat-number'>").append(stats.getAdminUsers()).append("</div>");
            html.append("<div class='stat-label'>Administrators</div>");
            html.append("</div>");
            html.append("<div class='stat-card'>");
            html.append("<div class='stat-number'>").append(stats.getEmployeeUsers()).append("</div>");
            html.append("<div class='stat-label'>Employees</div>");
            html.append("</div>");
            html.append("<div class='stat-card'>");
            html.append("<div class='stat-number'>").append(sessionManager.getActiveSessionCount()).append("</div>");
            html.append("<div class='stat-label'>Active Sessions</div>");
            html.append("</div>");
            html.append("</div>");
        }

        private void generateSuppliersView(StringBuilder html, User currentUser) {
            html.append("<h2>Supplier Management</h2>");
            
            if (currentUser != null && currentUser.isAdmin()) {
                html.append("<div style='margin-bottom: 20px;'>");
                html.append("<h3>Add New Supplier</h3>");
                html.append("<form method='post' action='/' style='background-color: #f8f9fa; padding: 15px; border-radius: 6px;'>");
                html.append("<input type='hidden' name='action' value='add_supplier' />");
                html.append("Name: <input type='text' name='name' required style='margin: 5px;' />");
                html.append("Contact Person: <input type='text' name='contact' required style='margin: 5px;' />");
                html.append("Email: <input type='email' name='email' required style='margin: 5px;' />");
                html.append("Phone: <input type='tel' name='phone' required style='margin: 5px;' />");
                html.append("<button type='submit'>Add Supplier</button>");
                html.append("</form>");
                html.append("</div>");
            }
            
            html.append("<h3>Current Suppliers</h3>");
            html.append("<table border='1' cellpadding='5' cellspacing='0' style='width: 100%; border-collapse: collapse;'>");
            html.append("<tr><th>ID</th><th>Name</th><th>Contact</th><th>Email</th><th>Phone</th><th>Status</th></tr>");
            
            for (Supplier supplier : supplierManager.getActiveSuppliers()) {
                html.append("<tr>");
                html.append("<td>").append(supplier.getId()).append("</td>");
                html.append("<td>").append(supplier.getName()).append("</td>");
                html.append("<td>").append(supplier.getContact()).append("</td>");
                html.append("<td>").append(supplier.getEmail()).append("</td>");
                html.append("<td>").append(supplier.getPhone()).append("</td>");
                html.append("<td>").append(supplier.isActive() ? "Active" : "Inactive").append("</td>");
                html.append("</tr>");
            }
            html.append("</table>");
        }

        private void generateTransactionsView(StringBuilder html, User currentUser) {
            html.append("<h2>Transaction Management</h2>");
            
            if (currentUser != null && currentUser.isAdmin()) {
                html.append("<div style='margin-bottom: 20px;'>");
                html.append("<h3>Quick Transaction Summary</h3>");
                html.append("<div class='stats-container'>");
                html.append("<div class='stat-card'>");
                html.append("<div class='stat-number'>").append(transactionManager.getTransactionCount()).append("</div>");
                html.append("<div class='stat-label'>Total Transactions</div>");
                html.append("</div>");
                html.append("<div class='stat-card'>");
                html.append("<div class='stat-number'>$").append(String.format("%.2f", transactionManager.getTotalSales())).append("</div>");
                html.append("<div class='stat-label'>Total Sales</div>");
                html.append("</div>");
                html.append("<div class='stat-card'>");
                html.append("<div class='stat-number'>$").append(String.format("%.2f", transactionManager.getTotalPurchases())).append("</div>");
                html.append("<div class='stat-label'>Total Purchases</div>");
                html.append("</div>");
                html.append("</div>");
                html.append("</div>");
            }
            
            html.append("<h3>Recent Transactions</h3>");
            html.append("<table border='1' cellpadding='5' cellspacing='0' style='width: 100%; border-collapse: collapse;'>");
            html.append("<tr><th>ID</th><th>Type</th><th>Reference</th><th>Date</th><th>Amount</th><th>User</th></tr>");
            
            for (Transaction transaction : transactionManager.getRecentTransactions(20)) {
                html.append("<tr>");
                html.append("<td>").append(transaction.getId()).append("</td>");
                html.append("<td>").append(transaction.getType()).append("</td>");
                html.append("<td>").append(transaction.getReference()).append("</td>");
                html.append("<td>").append(transaction.getDate().toLocalDate()).append("</td>");
                html.append("<td>$").append(String.format("%.2f", transaction.getTotalAmount())).append("</td>");
                html.append("<td>").append(transaction.getUserId()).append("</td>");
                html.append("</tr>");
            }
            html.append("</table>");
        }
    }
}