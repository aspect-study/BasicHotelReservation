package systems.com.hotel.dao.implementation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import systems.com.hotel.config.DatabaseConnection;
import systems.com.hotel.dao.SessionDAO;
import systems.com.hotel.dao.UserDAO;
import systems.com.hotel.dto.SessionDTO;

public class SessionDAOImpl implements SessionDAO {
    private final UserDAO userDAO;

    public SessionDAOImpl(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    @Override
    public void add(SessionDTO session) throws SQLException {
        String sql = """
            INSERT INTO sessions 
            (session_id, user_id, login_time, expiry_time, is_active) 
            VALUES (?, ?, ?, ?, ?)
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, session.getSessionId());
            stmt.setInt(2, session.getUserId());
            stmt.setTimestamp(3, session.getLoginTime());
            stmt.setTimestamp(4, session.getExpiryTime());
            stmt.setBoolean(5, session.isActive());
            
            stmt.executeUpdate();
        }
    }

    @Override
    public void update(SessionDTO session) throws SQLException {
        String sql = """
            UPDATE sessions 
            SET expiry_time = ?, is_active = ? 
            WHERE session_id = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, session.getExpiryTime());
            stmt.setBoolean(2, session.isActive());
            stmt.setString(3, session.getSessionId());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Session update failed, no rows affected.");
            }
        }
    }

    @Override
    public SessionDTO findBySessionId(String sessionId) throws SQLException {
        String sql = "SELECT * FROM sessions WHERE session_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, sessionId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSession(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<SessionDTO> findByUserId(int userId) throws SQLException {
        List<SessionDTO> sessions = new ArrayList<>();
        String sql = "SELECT * FROM sessions WHERE user_id = ? ORDER BY login_time DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    sessions.add(mapResultSetToSession(rs));
                }
            }
        }
        return sessions;
    }

    @Override
    public void deactivate(String sessionId) throws SQLException {
        String sql = "UPDATE sessions SET is_active = false WHERE session_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, sessionId);
            stmt.executeUpdate();
        }
    }

    @Override
    public void deactivateAllUserSessions(int userId) throws SQLException {
        String sql = "UPDATE sessions SET is_active = false WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        }
    }

    @Override
    public void cleanExpiredSessions() throws SQLException {
        String sql = """
            DELETE FROM sessions 
            WHERE expiry_time < CURRENT_TIMESTAMP 
            OR is_active = false
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.executeUpdate(sql);
        }
    }

    private SessionDTO mapResultSetToSession(ResultSet rs) throws SQLException {
        SessionDTO session = new SessionDTO();
        session.setSessionId(rs.getString("session_id"));
        session.setUserId(rs.getInt("user_id"));
        session.setLoginTime(rs.getTimestamp("login_time"));
        session.setExpiryTime(rs.getTimestamp("expiry_time"));
        session.setActive(rs.getBoolean("is_active"));

        // Load associated user
        session.setUser(userDAO.findById(session.getUserId()));

        return session;
    }
}
