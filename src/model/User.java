package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class User {
    private int id;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private UserRole role;
    private LocalDateTime createdDate;
    private LocalDateTime lastLogin;
    private boolean isActive;
    private boolean twoFactorEnabled;
    private String twoFactorSecret;
    private LocalDateTime passwordResetExpiry;
    private String passwordResetToken;
    private String phoneNumber; // For SMS 2FA

    public enum UserRole {
        ADMIN("Administrator", "Full system access"),
        EMPLOYEE("Employee", "Limited inventory access");

        private final String displayName;
        private final String description;

        UserRole(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        public String getDisplayName() { return displayName; }
        public String getDescription() { return description; }
    }

    public User(int id, String username, String password, String fullName, String email, UserRole role) {
        this.id = id;
        this.username = username;
        this.password = password; // In production, this should be hashed
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.createdDate = LocalDateTime.now();
        this.isActive = true;
    }

    // Getters
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public UserRole getRole() { return role; }
    public LocalDateTime getCreatedDate() { return createdDate; }
    public LocalDateTime getLastLogin() { return lastLogin; }
    public boolean isActive() { return isActive; }

    // Setters
    public void setPassword(String password) { this.password = password; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setEmail(String email) { this.email = email; }
    public void setRole(UserRole role) { this.role = role; }
    public void setActive(boolean active) { this.isActive = active; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }

    // Business methods
    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    public boolean isEmployee() {
        return role == UserRole.EMPLOYEE;
    }

    public boolean validatePassword(String inputPassword) {
        // In production, use proper password hashing (BCrypt, etc.)
        return this.password.equals(inputPassword);
    }

    public String getFormattedCreatedDate() {
        return createdDate.format(DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm"));
    }

    public String getFormattedLastLogin() {
        if (lastLogin == null) return "Never";
        return lastLogin.format(DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm"));
    }

    public void updateLastLogin() {
        this.lastLogin = LocalDateTime.now();
    }

    // Two-factor authentication methods
    public boolean isTwoFactorEnabled() { return twoFactorEnabled; }
    public String getTwoFactorSecret() { return twoFactorSecret; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getPasswordResetToken() { return passwordResetToken; }
    public LocalDateTime getPasswordResetExpiry() { return passwordResetExpiry; }

    public void setTwoFactorEnabled(boolean enabled) { this.twoFactorEnabled = enabled; }
    public void setTwoFactorSecret(String secret) { this.twoFactorSecret = secret; }
    public void setPasswordResetToken(String token) { this.passwordResetToken = token; }
    public void setPasswordResetExpiry(LocalDateTime expiry) { this.passwordResetExpiry = expiry; }

    public void enableTwoFactor(String secret) {
        this.twoFactorEnabled = true;
        this.twoFactorSecret = secret;
    }

    public void disableTwoFactor() {
        this.twoFactorEnabled = false;
        this.twoFactorSecret = null;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    // Password reset methods
    public void generatePasswordReset() {
        this.passwordResetToken = UUID.randomUUID().toString();
        this.passwordResetExpiry = LocalDateTime.now().plusHours(24);
    }

    public boolean isPasswordResetValid(String token) {
        return token.equals(passwordResetToken) &&
               LocalDateTime.now().isBefore(passwordResetExpiry);
    }

    public void clearPasswordReset() {
        this.passwordResetToken = null;
        this.passwordResetExpiry = null;
    }

    public void changePassword(String newPassword) {
        // In production, implement proper password hashing here
        this.password = newPassword;
        clearPasswordReset();
    }
}