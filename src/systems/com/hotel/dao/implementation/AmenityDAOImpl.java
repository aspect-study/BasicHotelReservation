package systems.com.hotel.dao.implementation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import systems.com.hotel.config.DatabaseConnection;
import systems.com.hotel.dao.AmenityDAO;
import systems.com.hotel.dto.AmenityDTO;

public class AmenityDAOImpl implements AmenityDAO {

    @Override
    public void add(AmenityDTO amenity) throws SQLException {
        String sql = "INSERT INTO amenities (name, description) VALUES (?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, amenity.getName());
            stmt.setString(2, amenity.getDescription());
            
            stmt.executeUpdate();
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    amenity.setAmenityId(generatedKeys.getInt(1));
                }
            }
        }
    }

    @Override
    public void update(AmenityDTO amenity) throws SQLException {
        String sql = "UPDATE amenities SET name = ?, description = ? WHERE amenity_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, amenity.getName());
            stmt.setString(2, amenity.getDescription());
            stmt.setInt(3, amenity.getAmenityId());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Amenity update failed, no rows affected.");
            }
        }
    }

    @Override
    public void delete(int amenityId) throws SQLException {
        // First check if the amenity is in use
        if (isInUse(amenityId)) {
            throw new SQLException("Cannot delete amenity as it is associated with room types.");
        }

        String sql = "DELETE FROM amenities WHERE amenity_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, amenityId);
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Amenity deletion failed, no rows affected.");
            }
        }
    }

    @Override
    public AmenityDTO findById(int id) throws SQLException {
        String sql = "SELECT * FROM amenities WHERE amenity_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAmenity(rs);
                }
            }
        }
        return null;
    }

    @Override
    public AmenityDTO findByName(String name) throws SQLException {
        String sql = "SELECT * FROM amenities WHERE name = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, name);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAmenity(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<AmenityDTO> findAll() throws SQLException {
        List<AmenityDTO> amenities = new ArrayList<>();
        String sql = "SELECT * FROM amenities ORDER BY name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                amenities.add(mapResultSetToAmenity(rs));
            }
        }
        return amenities;
    }

    @Override
    public List<AmenityDTO> findByRoomType(int roomTypeId) throws SQLException {
        List<AmenityDTO> amenities = new ArrayList<>();
        String sql = """
            SELECT a.* 
            FROM amenities a 
            JOIN room_type_amenities rta ON a.amenity_id = rta.amenity_id 
            WHERE rta.room_type_id = ?
            ORDER BY a.name
        """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, roomTypeId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    amenities.add(mapResultSetToAmenity(rs));
                }
            }
        }
        return amenities;
    }

    @Override
    public boolean isInUse(int amenityId) throws SQLException {
        String sql = "SELECT 1 FROM room_type_amenities WHERE amenity_id = ? LIMIT 1";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, amenityId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private AmenityDTO mapResultSetToAmenity(ResultSet rs) throws SQLException {
        AmenityDTO amenity = new AmenityDTO();
        amenity.setAmenityId(rs.getInt("amenity_id"));
        amenity.setName(rs.getString("name"));
        amenity.setDescription(rs.getString("description"));
        return amenity;
    }
}