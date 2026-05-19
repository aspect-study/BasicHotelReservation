package systems.com.hotel.dao.implementation;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import systems.com.hotel.config.DatabaseConnection;
import systems.com.hotel.dao.ReservationDAO;
import systems.com.hotel.dao.RoomDAO;
import systems.com.hotel.dao.UserDAO;
import systems.com.hotel.dto.ReservationDTO;

public class ReservationDAOImpl implements ReservationDAO {
    private final RoomDAO roomDAO;
    private final UserDAO userDAO;

    public ReservationDAOImpl(RoomDAO roomDAO, UserDAO userDAO) {
        this.roomDAO = roomDAO;
        this.userDAO = userDAO;
    }

    @Override
    public ReservationDTO add(ReservationDTO reservation) throws SQLException {
        String sql = """
            INSERT INTO reservations 
            (user_id, room_id, check_in_date, check_out_date, status, 
             total_price, number_of_guests, special_requests) 
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Start transaction
            conn.setAutoCommit(false);
            
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, reservation.getUserId());
                stmt.setInt(2, reservation.getRoomId());
                stmt.setDate(3, reservation.getCheckInDate());
                stmt.setDate(4, reservation.getCheckOutDate());
                stmt.setString(5, reservation.getStatus());
                stmt.setDouble(6, reservation.getTotalPrice());
                stmt.setInt(7, reservation.getNumberOfGuests());
                stmt.setString(8, reservation.getSpecialRequests());
                
                stmt.executeUpdate();
                
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        reservation.setReservationId(generatedKeys.getInt(1));
                    }
                }
                
                // Update room status
                updateRoomStatus(conn, reservation.getRoomId(), "occupied");
                
                // Commit transaction
                conn.commit();
                return findById(reservation.getReservationId());
                
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public void update(ReservationDTO reservation) throws SQLException {
        String sql = """
            UPDATE reservations 
            SET status = ?, total_price = ?, number_of_guests = ?, 
                special_requests = ?, updated_at = CURRENT_TIMESTAMP 
            WHERE reservation_id = ?
        """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, reservation.getStatus());
            stmt.setDouble(2, reservation.getTotalPrice());
            stmt.setInt(3, reservation.getNumberOfGuests());
            stmt.setString(4, reservation.getSpecialRequests());
            stmt.setInt(5, reservation.getReservationId());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Reservation update failed, no rows affected.");
            }
        }
    }

    @Override
    public ReservationDTO findById(int id) throws SQLException {
        String sql = "SELECT * FROM reservations WHERE reservation_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToReservation(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<ReservationDTO> findByUserId(int userId) throws SQLException {
        List<ReservationDTO> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE user_id = ? ORDER BY check_in_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reservations.add(mapResultSetToReservation(rs));
                }
            }
        }
        return reservations;
    }

    @Override
    public List<ReservationDTO> findByDateRange(Date startDate, Date endDate) throws SQLException {
        List<ReservationDTO> reservations = new ArrayList<>();
        String sql = """
            SELECT * FROM reservations 
            WHERE (check_in_date BETWEEN ? AND ?) 
            OR (check_out_date BETWEEN ? AND ?) 
            ORDER BY check_in_date
        """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, startDate);
            stmt.setDate(2, endDate);
            stmt.setDate(3, startDate);
            stmt.setDate(4, endDate);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reservations.add(mapResultSetToReservation(rs));
                }
            }
        }
        return reservations;
    }

    @Override
    public List<ReservationDTO> findByStatus(String status) throws SQLException {
        List<ReservationDTO> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE status = ? ORDER BY check_in_date";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reservations.add(mapResultSetToReservation(rs));
                }
            }
        }
        return reservations;
    }

    @Override
    public boolean isRoomAvailable(int roomId, Date checkIn, Date checkOut) throws SQLException {
        String sql = """
            SELECT COUNT(*) FROM reservations 
            WHERE room_id = ? 
            AND status != 'cancelled' 
            AND ((check_in_date BETWEEN ? AND ?) 
            OR (check_out_date BETWEEN ? AND ?))
        """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, roomId);
            stmt.setDate(2, checkIn);
            stmt.setDate(3, checkOut);
            stmt.setDate(4, checkIn);
            stmt.setDate(5, checkOut);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) == 0;
                }
            }
        }
        return false;
    }

    @Override
    public void cancel(int reservationId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            try {
                // Get reservation details
                ReservationDTO reservation = findById(reservationId);
                if (reservation == null) {
                    throw new SQLException("Reservation not found");
                }
                
                // Update reservation status
                String sql = "UPDATE reservations SET status = 'cancelled', updated_at = CURRENT_TIMESTAMP WHERE reservation_id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setInt(1, reservationId);
                    stmt.executeUpdate();
                }
                
                // Update room status
                updateRoomStatus(conn, reservation.getRoomId(), "available");
                
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private void updateRoomStatus(Connection conn, int roomId, String status) throws SQLException {
        String sql = "UPDATE rooms SET status = ? WHERE room_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, roomId);
            stmt.executeUpdate();
        }
    }

    private ReservationDTO mapResultSetToReservation(ResultSet rs) throws SQLException {
        ReservationDTO reservation = new ReservationDTO();
        reservation.setReservationId(rs.getInt("reservation_id"));
        reservation.setUserId(rs.getInt("user_id"));
        reservation.setRoomId(rs.getInt("room_id"));
        reservation.setCheckInDate(rs.getDate("check_in_date"));
        reservation.setCheckOutDate(rs.getDate("check_out_date"));
        reservation.setStatus(rs.getString("status"));
        reservation.setTotalPrice(rs.getDouble("total_price"));
        reservation.setNumberOfGuests(rs.getInt("number_of_guests"));
        reservation.setSpecialRequests(rs.getString("special_requests"));
        reservation.setCreatedAt(rs.getTimestamp("created_at"));
        reservation.setUpdatedAt(rs.getTimestamp("updated_at"));

        // Load related objects
        reservation.setUser(userDAO.findById(reservation.getUserId()));
        reservation.setRoom(roomDAO.findById(reservation.getRoomId()));

        return reservation;
    }
}
