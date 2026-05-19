package systems.com.hotel.dto;

import java.sql.Timestamp;

public class SessionDTO {
    private String sessionId;
    private int userId;
    private Timestamp loginTime;
    private Timestamp expiryTime;
    private boolean isActive;
    private UserDTO user; // Reference to user object

    public SessionDTO() {
        this.loginTime = new Timestamp(System.currentTimeMillis());
        // Default session expiry time (e.g., 24 hours from login)
        this.expiryTime = new Timestamp(System.currentTimeMillis() + (24 * 60 * 60 * 1000));
        this.isActive = true;
    }

    public SessionDTO(String sessionId, int userId) {
        this();
        this.sessionId = sessionId;
        this.userId = userId;
    }

    // Getters and Setters
    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Timestamp getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(Timestamp loginTime) {
        this.loginTime = loginTime;
    }

    public Timestamp getExpiryTime() {
        return expiryTime;
    }

    public void setExpiryTime(Timestamp expiryTime) {
        this.expiryTime = expiryTime;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    // Utility method to check if session is expired
    public boolean isExpired() {
        return !isActive || expiryTime.before(new Timestamp(System.currentTimeMillis()));
    }
}
