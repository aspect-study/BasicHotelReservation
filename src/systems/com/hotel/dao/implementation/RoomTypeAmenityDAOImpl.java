package systems.com.hotel.dao.implementation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import systems.com.hotel.config.DatabaseConnection;
import systems.com.hotel.dao.AmenityDAO;
import systems.com.hotel.dao.RoomTypeAmenityDAO;
import systems.com.hotel.dao.RoomTypeDAO;
import systems.com.hotel.dto.RoomTypeAmenityDTO;

public class RoomTypeAmenityDAOImpl implements RoomTypeAmenityDAO {
    private final RoomTypeDAO roomTypeDAO;
    private final AmenityDAO amenityDAO;

    public RoomTypeAmenityDAOImpl(RoomTypeDAO roomTypeDAO, AmenityDAO amenityDAO) {
        this.roomTypeDAO = roomTypeDAO;
        this.amenityDAO = amenityDAO;
    }

    @Override
    public void add(RoomTypeAmenityDTO roomTypeAmenity) throws SQLException {
        String sql = "INSERT INTO room_type_amenities (room_type_id, amenity_id) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, roomTypeAmenity.getRoomTypeId());
            stmt.setInt(2, roomTypeAmenity.getAmenityId());
            
            stmt.executeUpdate();
        }
    }

    @Override
    public void addBatch(List<RoomTypeAmenityDTO> roomTypeAmenities) throws SQLException {
        String sql = "INSERT INTO room_type_amenities (room_type_id, amenity_id) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            conn.setAutoCommit(false);
            
            try {
                for (RoomTypeAmenityDTO rta : roomTypeAmenities) {
                    stmt.setInt(1, rta.getRoomTypeId());
                    stmt.setInt(2, rta.getAmenityId());
                    stmt.addBatch();
                }
                
                stmt.executeBatch();
                conn.commit();
                
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public void remove(int roomTypeId, int amenityId) throws SQLException {
        String sql = "DELETE FROM room_type_amenities WHERE room_type_id = ? AND amenity_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, roomTypeId);
            stmt.setInt(2, amenityId);
            
            stmt.executeUpdate();
        }
    }

    @Override
    public void removeAllByRoomType(int roomTypeId) throws SQLException {
        String sql = "DELETE FROM room_type_amenities WHERE room_type_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, roomTypeId);
            stmt.executeUpdate();
        }
    }

    @Override
    public List<RoomTypeAmenityDTO> findByRoomType(int roomTypeId) throws SQLException {
        List<RoomTypeAmenityDTO> amenities = new ArrayList<>();
        String sql = "SELECT * FROM room_type_amenities WHERE room_type_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, roomTypeId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    amenities.add(mapResultSetToRoomTypeAmenity(rs));
                }
            }
        }
        return amenities;
    }

    @Override
    public List<RoomTypeAmenityDTO> findByAmenity(int amenityId) throws SQLException {
        List<RoomTypeAmenityDTO> roomTypes = new ArrayList<>();
        String sql = "SELECT * FROM room_type_amenities WHERE amenity_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, amenityId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    roomTypes.add(mapResultSetToRoomTypeAmenity(rs));
                }
            }
        }
        return roomTypes;
    }

    @Override
    public boolean exists(int roomTypeId, int amenityId) throws SQLException {
        String sql = "SELECT 1 FROM room_type_amenities WHERE room_type_id = ? AND amenity_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, roomTypeId);
            stmt.setInt(2, amenityId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public void updateRoomTypeAmenities(int roomTypeId, List<Integer> amenityIds) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            try {
                // Remove all existing amenities for this room type
                removeAllByRoomType(roomTypeId);
                
                // Add new amenities
                String insertSql = "INSERT INTO room_type_amenities (room_type_id, amenity_id) VALUES (?, ?)";
                try (PreparedStatement stmt = conn.prepareStatement(insertSql)) {
                    for (Integer amenityId : amenityIds) {
                        stmt.setInt(1, roomTypeId);
                        stmt.setInt(2, amenityId);
                        stmt.addBatch();
                    }
                    stmt.executeBatch();
                }
                
                conn.commit();
                
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private RoomTypeAmenityDTO mapResultSetToRoomTypeAmenity(ResultSet rs) throws SQLException {
        RoomTypeAmenityDTO rta = new RoomTypeAmenityDTO();
        rta.setRoomTypeId(rs.getInt("room_type_id"));
        rta.setAmenityId(rs.getInt("amenity_id"));

        // Load related objects
        rta.setRoomType(roomTypeDAO.findById(rta.getRoomTypeId()));
        rta.setAmenity(amenityDAO.findById(rta.getAmenityId()));

        return rta;
    }
}