package systems.com.hotel.dao.implementation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import systems.com.hotel.config.DatabaseConnection;
import systems.com.hotel.dao.RoomTypeDAO;
import systems.com.hotel.dto.RoomTypeDTO;

public class RoomTypeImpl implements RoomTypeDAO {

	@Override
	public void add(RoomTypeDTO roomType) throws SQLException {
		String sql = 
				"""
				INSERT INTO 
				room_types 
				(name, base_price, capacity) 
				VALUES 
				(?, ? , ?); 
				""";
		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement ps = 
						conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, roomType.getName());
			ps.setDouble(2, roomType.getBasePrice());
			ps.setInt(3, roomType.getCapacity());

			ps.executeUpdate();

			try(ResultSet key = ps.getGeneratedKeys()) {
				if (key.next()) {
					roomType.setRoomTypeId(key.getInt(1));
				}
			}
		}
		
	}

	@Override
    public RoomTypeDTO findById(int id) throws SQLException {
        String sql = "SELECT * FROM room_types WHERE room_type_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToRoomType(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<RoomTypeDTO> findAll() throws SQLException {
        List<RoomTypeDTO> roomTypes = new ArrayList<>();
        String sql = "SELECT * FROM room_types";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                roomTypes.add(mapResultSetToRoomType(rs));
            }
        }
        return roomTypes;
    }

    private RoomTypeDTO mapResultSetToRoomType(ResultSet rs) throws SQLException {
        RoomTypeDTO roomType = new RoomTypeDTO(
            rs.getString("name"),
            rs.getDouble("base_price"),
            rs.getInt("capacity")
        );
        roomType.setRoomTypeId(rs.getInt("room_type_id"));
        return roomType;
    }

	@Override
	public void delete(int id) throws SQLException {
		String sql = "DELETE FROM room_types WHERE room_type_id = ?";
		
		try (Connection conn = DatabaseConnection.getConnection();
	             PreparedStatement ps = conn.prepareStatement(sql)) {
			
			ps.setInt(1, id);
			int rowsAffected = ps.executeUpdate();
			if (rowsAffected == 0) {
				throw new SQLException("Room type deletion failed, no rows affected.");
			}
		}
		
	}

	@Override
	public void update(RoomTypeDTO roomType) throws SQLException {
		String sql = 
				"""
				UDPATE room_types
				SET name = ?, base_price = ?, capacity = ?
				WHERE room_type_id = ?
				""";
		try (Connection conn = DatabaseConnection.getConnection();
	             PreparedStatement ps = conn.prepareStatement(sql)) {
			
			ps.setString(1, roomType.getName());
			ps.setDouble(2, roomType.getBasePrice());
			ps.setInt(3, roomType.getCapacity());
			ps.setInt(4, roomType.getRoomTypeId());
			
			int rowsAffected = ps.executeUpdate();
			if (rowsAffected == 0) {
				throw new SQLException("Room type update failed, no rows affected.");
			}
		
		}
	}

}
