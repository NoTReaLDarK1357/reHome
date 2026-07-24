package ir.aut.ce.ap.frontend.util;

public class SessionManager {

    private static SessionManager instance;

    private String token;      // توکن JWT
    private Long userId;       // شناسه‌ی کاربر
    private String username;   // نام کاربری
    private String role;       // نقش: USER یا ADMIN

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    // Bulk setter (Keep this as it's perfect)
    public void saveSession(String token, Long userId, String username, String role) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.role = role;
    }

    public void clearSession() {
        this.token = null;
        this.userId = null;
        this.username = null;
        this.role = null;
    }

    public boolean isLoggedIn() {
        return token != null;
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }

    // Individual Getters
    public String getToken() { return token; }
    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getRole() { return role; }

    // Individual Setters (Added for future flexibility)
    public void setToken(String token) { this.token = token; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setUsername(String username) { this.username = username; }
    public void setRole(String role) { this.role = role; }
}