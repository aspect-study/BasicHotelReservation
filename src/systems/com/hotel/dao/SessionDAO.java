package systems.com.hotel.dao;

import java.sql.SQLException;
import java.util.List;

import systems.com.hotel.dto.SessionDTO;

public interface SessionDAO {
    void add(SessionDTO session) throws SQLException;
    void update(SessionDTO session) throws SQLException;
    SessionDTO findBySessionId(String sessionId) throws SQLException;
    List<SessionDTO> findByUserId(int userId) throws SQLException;
    void deactivate(String sessionId) throws SQLException;
    void deactivateAllUserSessions(int userId) throws SQLException;
    void cleanExpiredSessions() throws SQLException;
}
