import model.*;
import model.User.UserRole;

public class Main {
    public static void main(String[] args) {
        // Create session manager
        SessionManager manager = new SessionManager();

        // Create test users
        User admin = new User(1, "admin", "pass123", "Admin User", "admin@test.com", UserRole.ADMIN);
        User employee = new User(2, "emp1", "pass456", "Test Employee", "emp@test.com", UserRole.EMPLOYEE);

        // Test session creation
        System.out.println("Creating sessions...");
        String adminSession = manager.createSession(admin);
        String empSession = manager.createSession(employee);

        // Display active sessions
        System.out.println("\nActive sessions: " + manager.getActiveSessionCount());
        
        // Test session validation
        System.out.println("\nTesting sessions:");
        System.out.println("Admin session valid: " + manager.isValidSession(adminSession));
        System.out.println("Employee session valid: " + manager.isValidSession(empSession));
        
        // Get current users
        User currentAdmin = manager.getCurrentUser(adminSession);
        System.out.println("\nCurrent admin user: " + currentAdmin.getFullName());
        
        // Check if specific user is logged in
        System.out.println("Is admin logged in? " + manager.isUserLoggedIn(1));
        
        // Invalidate a session
        System.out.println("\nInvalidating employee session...");
        manager.invalidateSession(empSession);
        System.out.println("Employee session valid: " + manager.isValidSession(empSession));
        System.out.println("Active sessions: " + manager.getActiveSessionCount());
    }
}