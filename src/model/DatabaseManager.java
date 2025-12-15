package model;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:inventory.db";
    private Connection connection;
    
    public DatabaseManager() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            initializeTables();
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
        }
    }
    
    private void initializeTables() throws SQLException {
        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                full_name TEXT NOT NULL,
                email TEXT UNIQUE NOT NULL,
                role TEXT NOT NULL,
                created_date TEXT NOT NULL,
                last_login TEXT,
                is_active INTEGER DEFAULT 1,
                two_factor_enabled INTEGER DEFAULT 0,
                two_factor_secret TEXT,
                password_reset_token TEXT,
                password_reset_expiry TEXT,
                phone_number TEXT
            )
        """;
        
        String createStocksTable = """
            CREATE TABLE IF NOT EXISTS stocks (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                category TEXT NOT NULL,
                quantity INTEGER NOT NULL,
                price REAL NOT NULL,
                reorder_level INTEGER NOT NULL,
                created_date TEXT NOT NULL,
                last_updated TEXT NOT NULL
            )
        """;
        
        String createTransactionsTable = """
            CREATE TABLE IF NOT EXISTS transactions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                type TEXT NOT NULL,
                total_amount REAL NOT NULL,
                timestamp TEXT NOT NULL,
                notes TEXT,
                FOREIGN KEY (user_id) REFERENCES users(id)
            )
        """;
        
        Statement stmt = connection.createStatement();
        stmt.execute(createUsersTable);
        stmt.execute(createStocksTable);
        stmt.execute(createTransactionsTable);
        stmt.close();
    }
    
    // User CRUD operations
    public int addUser(User user) throws SQLException {
        String sql = """
            INSERT INTO users (username, password, full_name, email, role, created_date, 
                             last_login, is_active, two_factor_enabled, two_factor_secret, 
                             password_reset_token, password_reset_expiry, phone_number)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        
        PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        pstmt.setString(1, user.getUsername());
        pstmt.setString(2, user.getPassword());
        pstmt.setString(3, user.getFullName());
        pstmt.setString(4, user.getEmail());
        pstmt.setString(5, user.getRole().name());
        pstmt.setString(6, formatDateTime(user.getCreatedDate()));
        pstmt.setString(7, user.getLastLogin() != null ? formatDateTime(user.getLastLogin()) : null);
        pstmt.setInt(8, user.isActive() ? 1 : 0);
        pstmt.setInt(9, user.isTwoFactorEnabled() ? 1 : 0);
        pstmt.setString(10, user.getTwoFactorSecret());
        pstmt.setString(11, user.getPasswordResetToken());
        pstmt.setString(12, user.getPasswordResetExpiry() != null ? formatDateTime(user.getPasswordResetExpiry()) : null);
        pstmt.setString(13, user.getPhoneNumber());
        
        pstmt.executeUpdate();
        ResultSet rs = pstmt.getGeneratedKeys();
        int id = 0;
        if (rs.next()) {
            id = rs.getInt(1);
        }
        pstmt.close();
        return id;
    }
    
    public User getUserByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setString(1, username);
        ResultSet rs = pstmt.executeQuery();
        
        User user = null;
        if (rs.next()) {
            user = mapResultSetToUser(rs);
        }
        
        rs.close();
        pstmt.close();
        return user;
    }
    
    public User getUserById(int id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, id);
        ResultSet rs = pstmt.executeQuery();
        
        User user = null;
        if (rs.next()) {
            user = mapResultSetToUser(rs);
        }
        
        rs.close();
        pstmt.close();
        return user;
    }
    
    public List<User> getAllUsers() throws SQLException {
        String sql = "SELECT * FROM users ORDER BY created_date DESC";
        Statement stmt = connection.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        
        List<User> users = new ArrayList<>();
        while (rs.next()) {
            users.add(mapResultSetToUser(rs));
        }
        
        rs.close();
        stmt.close();
        return users;
    }
    
    public void updateUser(User user) throws SQLException {
        String sql = """
            UPDATE users SET password = ?, full_name = ?, email = ?, role = ?, 
                           last_login = ?, is_active = ?, two_factor_enabled = ?, 
                           two_factor_secret = ?, password_reset_token = ?, 
                           password_reset_expiry = ?, phone_number = ?
            WHERE id = ?
        """;
        
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setString(1, user.getPassword());
        pstmt.setString(2, user.getFullName());
        pstmt.setString(3, user.getEmail());
        pstmt.setString(4, user.getRole().name());
        pstmt.setString(5, user.getLastLogin() != null ? formatDateTime(user.getLastLogin()) : null);
        pstmt.setInt(6, user.isActive() ? 1 : 0);
        pstmt.setInt(7, user.isTwoFactorEnabled() ? 1 : 0);
        pstmt.setString(8, user.getTwoFactorSecret());
        pstmt.setString(9, user.getPasswordResetToken());
        pstmt.setString(10, user.getPasswordResetExpiry() != null ? formatDateTime(user.getPasswordResetExpiry()) : null);
        pstmt.setString(11, user.getPhoneNumber());
        pstmt.setInt(12, user.getId());
        
        pstmt.executeUpdate();
        pstmt.close();
    }
    
    public void deleteUser(int id) throws SQLException {
        String sql = "DELETE FROM users WHERE id = ?";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, id);
        pstmt.executeUpdate();
        pstmt.close();
    }
    
    public int getUserCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM users";
        Statement stmt = connection.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        int count = 0;
        if (rs.next()) {
            count = rs.getInt(1);
        }
        rs.close();
        stmt.close();
        return count;
    }
    
    // Stock CRUD operations
    public int addStock(Stock stock) throws SQLException {
        String sql = """
            INSERT INTO stocks (name, category, quantity, price, reorder_level, created_date, last_updated)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        
        PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        pstmt.setString(1, stock.getName());
        pstmt.setString(2, stock.getCategory());
        pstmt.setInt(3, stock.getQuantity());
        pstmt.setDouble(4, stock.getPrice());
        pstmt.setInt(5, stock.getReorderLevel());
        pstmt.setString(6, LocalDateTime.now().toString());
        pstmt.setString(7, LocalDateTime.now().toString());
        
        pstmt.executeUpdate();
        ResultSet rs = pstmt.getGeneratedKeys();
        int id = 0;
        if (rs.next()) {
            id = rs.getInt(1);
        }
        pstmt.close();
        return id;
    }
    
    public List<Stock> getAllStocks() throws SQLException {
        String sql = "SELECT * FROM stocks ORDER BY name";
        Statement stmt = connection.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        
        List<Stock> stocks = new ArrayList<>();
        while (rs.next()) {
            stocks.add(mapResultSetToStock(rs));
        }
        
        rs.close();
        stmt.close();
        return stocks;
    }
    
    public void updateStock(Stock stock) throws SQLException {
        String sql = """
            UPDATE stocks SET name = ?, category = ?, quantity = ?, price = ?, 
                            reorder_level = ?, last_updated = ?
            WHERE id = ?
        """;
        
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setString(1, stock.getName());
        pstmt.setString(2, stock.getCategory());
        pstmt.setInt(3, stock.getQuantity());
        pstmt.setDouble(4, stock.getPrice());
        pstmt.setInt(5, stock.getReorderLevel());
        pstmt.setString(6, LocalDateTime.now().toString());
        pstmt.setInt(7, stock.getId());
        
        pstmt.executeUpdate();
        pstmt.close();
    }
    
    public void deleteStock(int id) throws SQLException {
        String sql = "DELETE FROM stocks WHERE id = ?";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, id);
        pstmt.executeUpdate();
        pstmt.close();
    }
    
    // Helper methods
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User(
            rs.getInt("id"),
            rs.getString("username"),
            rs.getString("password"),
            rs.getString("full_name"),
            rs.getString("email"),
            User.UserRole.valueOf(rs.getString("role"))
        );
        
        String lastLogin = rs.getString("last_login");
        if (lastLogin != null) {
            user.updateLastLogin();
        }
        
        user.setActive(rs.getInt("is_active") == 1);
        user.setTwoFactorEnabled(rs.getInt("two_factor_enabled") == 1);
        user.setTwoFactorSecret(rs.getString("two_factor_secret"));
        user.setPasswordResetToken(rs.getString("password_reset_token"));
        
        String resetExpiry = rs.getString("password_reset_expiry");
        if (resetExpiry != null) {
            user.setPasswordResetExpiry(parseDateTime(resetExpiry));
        }
        
        user.setPhoneNumber(rs.getString("phone_number"));
        
        return user;
    }
    
    private Stock mapResultSetToStock(ResultSet rs) throws SQLException {
        return new Stock(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("category"),
            rs.getInt("quantity"),
            rs.getDouble("price"),
            rs.getInt("reorder_level")
        );
    }
    
    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return null;
        return dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }
    
    private LocalDateTime parseDateTime(String dateTime) {
        if (dateTime == null || dateTime.isEmpty()) return null;
        return LocalDateTime.parse(dateTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }
    
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
}
