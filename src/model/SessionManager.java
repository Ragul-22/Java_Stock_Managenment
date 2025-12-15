package model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SessionManager {
    private final Map<String, UserSession> sessions = new HashMap<>();
    private static final int SESSION_TIMEOUT_MINUTES = 30;

    public static class UserSession {
        private final String sessionId;
        private final User user;
        private final LocalDateTime createdTime;
        private LocalDateTime lastAccessTime;

        public UserSession(String sessionId, User user) {
            this.sessionId = sessionId;
            this.user = user;
            this.createdTime = LocalDateTime.now();
            this.lastAccessTime = LocalDateTime.now();
        }

        public String getSessionId() { return sessionId; }
        public User getUser() { return user; }
        public LocalDateTime getCreatedTime() { return createdTime; }
        public LocalDateTime getLastAccessTime() { return lastAccessTime; }

        public void updateLastAccess() {
            this.lastAccessTime = LocalDateTime.now();
        }

        public boolean isExpired() {
            return lastAccessTime.isBefore(LocalDateTime.now().minusMinutes(SESSION_TIMEOUT_MINUTES));
        }

        public boolean isValid() {
            return !isExpired() && user.isActive();
        }
    }

    public String createSession(User user) {
        String sessionId = UUID.randomUUID().toString();
        UserSession session = new UserSession(sessionId, user);
        sessions.put(sessionId, session);
        cleanupExpiredSessions();
        return sessionId;
    }

    public UserSession getSession(String sessionId) {
        if (sessionId == null) return null;
        
        UserSession session = sessions.get(sessionId);
        if (session != null && session.isValid()) {
            session.updateLastAccess();
            return session;
        } else if (session != null) {
            // Remove expired session
            sessions.remove(sessionId);
        }
        return null;
    }

    public User getCurrentUser(String sessionId) {
        UserSession session = getSession(sessionId);
        return session != null ? session.getUser() : null;
    }

    public boolean isValidSession(String sessionId) {
        return getSession(sessionId) != null;
    }

    public void invalidateSession(String sessionId) {
        sessions.remove(sessionId);
    }

    public void cleanupExpiredSessions() {
        sessions.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }

    public int getActiveSessionCount() {
        cleanupExpiredSessions();
        return sessions.size();
    }

    public boolean isUserLoggedIn(int userId) {
        return sessions.values().stream()
                .anyMatch(session -> session.isValid() && session.getUser().getId() == userId);
    }
}