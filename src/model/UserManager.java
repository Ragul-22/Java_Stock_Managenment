package model;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserManager {
    private DatabaseManager dbManager;
    private List<User> users = new ArrayList<>();
    private int nextId = 1;

    public UserManager() {
        try {
            dbManager = new DatabaseManager();
            loadUsersFromDatabase();
            initializeDefaultUsers();
        } catch (Exception e) {
            System.err.println("Database initialization failed, using in-memory storage: " + e.getMessage());
            initializeDefaultUsers();
        }
    }

    private void loadUsersFromDatabase() {
        try {
            if (dbManager != null) {
                users = dbManager.getAllUsers();
                if (!users.isEmpty()) {
                    nextId = users.stream().mapToInt(User::getId).max().orElse(0) + 1;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading users from database: " + e.getMessage());
        }
    }

    private void initializeDefaultUsers() {
        // Create only a default admin account for system bootstrap if no users exist
        if (users.isEmpty()) {
            User admin = new User(
                nextId++,
                "admin",
                "admin123",
                "System Administrator",
                "admin@stocksystem.com",
                User.UserRole.ADMIN
            );
            users.add(admin);
            
            // Save to database if available
            if (dbManager != null) {
                try {
                    dbManager.addUser(admin);
                } catch (SQLException e) {
                    System.err.println("Error saving default admin to database: " + e.getMessage());
                }
            }
        }
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users);
    }

    public List<User> getActiveUsers() {
        return users.stream()
                .filter(User::isActive)
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }

    public Optional<User> findUserByUsername(String username) {
        return users.stream()
                .filter(user -> user.getUsername().equals(username) && user.isActive())
                .findFirst();
    }

    public Optional<User> findUserById(int id) {
        return users.stream()
                .filter(user -> user.getId() == id)
                .findFirst();
    }

    public boolean authenticateUser(String username, String password) {
        Optional<User> user = findUserByUsername(username);
        if (user.isPresent()) {
            boolean isValid = user.get().validatePassword(password);
            if (isValid) {
                user.get().updateLastLogin();
            }
            return isValid;
        }
        return false;
    }

    public User loginUser(String username, String password) {
        if (authenticateUser(username, password)) {
            return findUserByUsername(username).orElse(null);
        }
        return null;
    }

    public boolean addUser(String username, String password, String fullName, String email, User.UserRole role) {
        // Check if username already exists
        if (findUserByUsername(username).isPresent()) {
            return false;
        }

        User newUser = new User(nextId++, username, password, fullName, email, role);
        users.add(newUser);
        
        // Save to database
        if (dbManager != null) {
            try {
                dbManager.addUser(newUser);
            } catch (SQLException e) {
                System.err.println("Error saving user to database: " + e.getMessage());
            }
        }
        
        return true;
    }

    public boolean removeUser(int id) {
        // Don't allow removing the default admin user
        Optional<User> user = findUserById(id);
        if (user.isPresent() && !"admin".equals(user.get().getUsername())) {
            user.get().setActive(false);
            
            // Update database
            if (dbManager != null) {
                try {
                    dbManager.updateUser(user.get());
                } catch (SQLException e) {
                    System.err.println("Error updating user in database: " + e.getMessage());
                }
            }
            
            return true;
        }
        return false;
    }

    public boolean updateUser(int id, String fullName, String email, User.UserRole role) {
        Optional<User> user = findUserById(id);
        if (user.isPresent()) {
            user.get().setFullName(fullName);
            user.get().setEmail(email);
            user.get().setRole(role);
            
            // Update database
            if (dbManager != null) {
                try {
                    dbManager.updateUser(user.get());
                } catch (SQLException e) {
                    System.err.println("Error updating user in database: " + e.getMessage());
                }
            }
            
            return true;
        }
        return false;
    }

    public boolean changePassword(int id, String oldPassword, String newPassword) {
        Optional<User> user = findUserById(id);
        if (user.isPresent() && user.get().validatePassword(oldPassword)) {
            user.get().setPassword(newPassword);
            
            // Update database
            if (dbManager != null) {
                try {
                    dbManager.updateUser(user.get());
                } catch (SQLException e) {
                    System.err.println("Error updating password in database: " + e.getMessage());
                }
            }
            
            return true;
        }
        return false;
    }

    public UserStats getUserStats() {
        long totalUsers = users.stream().filter(User::isActive).count();
        long adminUsers = users.stream()
                .filter(User::isActive)
                .filter(User::isAdmin)
                .count();
        long employeeUsers = users.stream()
                .filter(User::isActive)
                .filter(User::isEmployee)
                .count();

        return new UserStats(totalUsers, adminUsers, employeeUsers);
    }

    public static class UserStats {
        private final long totalUsers;
        private final long adminUsers;
        private final long employeeUsers;

        public UserStats(long totalUsers, long adminUsers, long employeeUsers) {
            this.totalUsers = totalUsers;
            this.adminUsers = adminUsers;
            this.employeeUsers = employeeUsers;
        }

        public long getTotalUsers() { return totalUsers; }
        public long getAdminUsers() { return adminUsers; }
        public long getEmployeeUsers() { return employeeUsers; }
    }
}