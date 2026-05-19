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
import systems.com.hotel.dao.RoomPricingDAO;
import systems.com.hotel.dao.RoomTypeDAO;
import systems.com.hotel.dto.RoomPricingDTO;

public class RoomPricingDAOImpl implements RoomPricingDAO {
    private final RoomTypeDAO roomTypeDAO;

    public RoomPricingDAOImpl(RoomTypeDAO roomTypeDAO) {
        this.roomTypeDAO = roomTypeDAO;
    }

    @Override
    public void add(RoomPricingDTO pricing) throws SQLException {
        // Check for overlapping dates first
        if (hasOverlappingPricing(pricing.getRoomTypeId(), pricing.getStartDate(), 
                                pricing.getEndDate(), null)) {
            throw new SQLException("Overlapping pricing period exists for this room type");
        }

        String sql = "INSERT INTO room_pricing (room_type_id, start_date, end_date, price) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, pricing.getRoomTypeId());
            stmt.setDate(2, pricing.getStartDate());
            stmt.setDate(3, pricing.getEndDate());
            stmt.setDouble(4, pricing.getPrice());
            
            stmt.executeUpdate();
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    pricing.setPricingId(generatedKeys.getInt(1));
                }
            }
        }
    }

    @Override
    public void update(RoomPricingDTO pricing) throws SQLException {
        // Check for overlapping dates, excluding current pricing record
        if (hasOverlappingPricing(pricing.getRoomTypeId(), pricing.getStartDate(), 
                                pricing.getEndDate(), pricing.getPricingId())) {
            throw new SQLException("Overlapping pricing period exists for this room type");
        }

        String sql = "UPDATE room_pricing SET start_date = ?, end_date = ?, price = ? WHERE pricing_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, pricing.getStartDate());
            stmt.setDate(2, pricing.getEndDate());
            stmt.setDouble(3, pricing.getPrice());
            stmt.setInt(4, pricing.getPricingId());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Pricing update failed, no rows affected.");
            }
        }
    }

    @Override
    public void delete(int pricingId) throws SQLException {
        String sql = "DELETE FROM room_pricing WHERE pricing_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, pricingId);
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Pricing deletion failed, no rows affected.");
            }
        }
    }

    @Override
    public RoomPricingDTO findById(int id) throws SQLException {
        String sql = "SELECT * FROM room_pricing WHERE pricing_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToRoomPricing(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<RoomPricingDTO> findByRoomType(int roomTypeId) throws SQLException {
        List<RoomPricingDTO> pricings = new ArrayList<>();
        String sql = "SELECT * FROM room_pricing WHERE room_type_id = ? ORDER BY start_date";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, roomTypeId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    pricings.add(mapResultSetToRoomPricing(rs));
                }
            }
        }
        return pricings;
    }

    @Override
    public List<RoomPricingDTO> findByDateRange(Date startDate, Date endDate) throws SQLException {
        List<RoomPricingDTO> pricings = new ArrayList<>();
        String sql = """
            SELECT * FROM room_pricing 
            WHERE (start_date BETWEEN ? AND ?) 
            OR (end_date BETWEEN ? AND ?) 
            OR (start_date <= ? AND end_date >= ?)
            ORDER BY start_date
        """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, startDate);
            stmt.setDate(2, endDate);
            stmt.setDate(3, startDate);
            stmt.setDate(4, endDate);
            stmt.setDate(5, startDate);
            stmt.setDate(6, endDate);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    pricings.add(mapResultSetToRoomPricing(rs));
                }
            }
        }
        return pricings;
    }

    @Override
    public List<RoomPricingDTO> findCurrentPricing() throws SQLException {
        List<RoomPricingDTO> pricings = new ArrayList<>();
        String sql = """
            SELECT * FROM room_pricing 
            WHERE CURRENT_DATE BETWEEN start_date AND end_date 
            ORDER BY room_type_id
        """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                pricings.add(mapResultSetToRoomPricing(rs));
            }
        }
        return pricings;
    }

    @Override
    public double getEffectivePrice(int roomTypeId, Date date) throws SQLException {
        String sql = """
            SELECT price FROM room_pricing 
            WHERE room_type_id = ? 
            AND ? BETWEEN start_date AND end_date
        """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, roomTypeId);
            stmt.setDate(2, date);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("price");
                }
            }
        }
        
        // If no special pricing found, get base price from room type
        return roomTypeDAO.findById(roomTypeId).getBasePrice();
    }

    @Override
    public boolean hasOverlappingPricing(int roomTypeId, Date startDate, Date endDate, 
                                       Integer excludePricingId) throws SQLException {
        String sql = """
            SELECT 1 FROM room_pricing 
            WHERE room_type_id = ? 
            AND ((start_date BETWEEN ? AND ?) 
            OR (end_date BETWEEN ? AND ?) 
            OR (start_date <= ? AND end_date >= ?))
        """ + (excludePricingId != null ? " AND pricing_id != ?" : "");
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, roomTypeId);
            stmt.setDate(2, startDate);
            stmt.setDate(3, endDate);
            stmt.setDate(4, startDate);
            stmt.setDate(5, endDate);
            stmt.setDate(6, startDate);
            stmt.setDate(7, endDate);
            
            if (excludePricingId != null) {
                stmt.setInt(8, excludePricingId);
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private RoomPricingDTO mapResultSetToRoomPricing(ResultSet rs) throws SQLException {
        RoomPricingDTO pricing = new RoomPricingDTO();
        pricing.setPricingId(rs.getInt("pricing_id"));
        pricing.setRoomTypeId(rs.getInt("room_type_id"));
        pricing.setStartDate(rs.getDate("start_date"));
        pricing.setEndDate(rs.getDate("end_date"));
        pricing.setPrice(rs.getDouble("price"));

        // Load related room type
        pricing.setRoomType(roomTypeDAO.findById(pricing.getRoomTypeId()));

        return pricing;
    }
}