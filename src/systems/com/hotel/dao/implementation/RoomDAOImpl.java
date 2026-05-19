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
import systems.com.hotel.dao.RoomDAO;
import systems.com.hotel.dao.RoomTypeDAO;
import systems.com.hotel.dto.RoomDTO;
import systems.com.hotel.dto.RoomTypeDTO;

public class RoomDAOImpl implements RoomDAO {

	private final RoomTypeDAO roomTypeDAO;

	public RoomDAOImpl(RoomTypeDAO roomTypeDAO) {
		this.roomTypeDAO = roomTypeDAO;
	}

	@Override
	public void add(RoomDTO room) throws SQLException {
		String sql = "INSERT INTO rooms (room_number, room_type_id, status) VALUES (?, ?, ?)";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			stmt.setString(1, room.getRoomNumber());
			stmt.setInt(2, room.getRoomTypeId());
			stmt.setString(3, room.getStatus());

			stmt.executeUpdate();

			try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
				if (generatedKeys.next()) {
					room.setRoomId(generatedKeys.getInt(1));
				}
			}
		}
	}

	@Override
	public List<RoomDTO> findAvailable(Date checkIn, Date checkOut) throws SQLException {
		String sql = 
				"""
				    SELECT r.* FROM rooms r 
				    WHERE r.status = 'available' 
				    AND r.room_id NOT IN (
				        SELECT room_id FROM reservations 
				        WHERE (check_in_date <= ? AND check_out_date >= ?)
				        AND status != 'cancelled'
				    )
				""";

		List<RoomDTO> availableRooms = new ArrayList<>();

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setDate(1, checkOut);
			stmt.setDate(2, checkIn);

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					RoomDTO room = mapResultSetToRoom(rs);
					// Load room type information
					RoomTypeDTO roomType = roomTypeDAO.findById(room.getRoomTypeId());
					room.setRoomType(roomType);
					availableRooms.add(room);
				}
			}
		}
		return availableRooms;
	}

	private RoomDTO mapResultSetToRoom(ResultSet rs) throws SQLException {
		RoomDTO room = new RoomDTO(
				rs.getString("room_number"),
				rs.getInt("room_type_id")
				);
		room.setRoomId(rs.getInt("room_id"));
		room.setStatus(rs.getString("status"));
		return room;
	}

	@Override
	public void update(RoomDTO room) throws SQLException {
		String sql = 
				"""
				UPDATE rooms
				SET room_number = ?, room_type_id = ? status = ? 
				WHERE room_id = ?;
				""";
		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, room.getRoomNumber());
			stmt.setInt(2, room.getRoomTypeId());
			stmt.setString(3, room.getStatus());
			stmt.setInt(4, room.getRoomId());

			int rowsAffected = stmt.executeUpdate();
			if (rowsAffected == 0) {
				throw new SQLException("Room update failed, no rows affected.");
			}
		}

	}

	@Override
	public RoomDTO findById(int id) throws SQLException {
		String sql = "SELECT * FROM rooms WHERE room_id = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, id);

			try(ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					RoomDTO room = mapResultSetToRoom(rs);
					RoomTypeDTO roomType = roomTypeDAO.findById(room.getRoomTypeId());
					room.setRoomType(roomType);
					return room;
				}
			}
		}

		return null;
	}

	@Override
	public RoomDTO findByRoomNumber(String roomNumber) throws SQLException {
		String sql = "SELECT * FROM rooms WHERE room_number = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, roomNumber);
			try(ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					RoomDTO room = mapResultSetToRoom(rs);
					RoomTypeDTO roomType = roomTypeDAO.findById(room.getRoomTypeId());
					room.setRoomType(roomType);
					return room;
				}
			}

		}
		return null;
	}

	@Override
	public List<RoomDTO> findAll() throws SQLException {
		List<RoomDTO> rooms = new ArrayList<>();
		String sql = "SELECT * FROM rooms";

		try (Connection conn = DatabaseConnection.getConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {
			
			while(rs.next()) {
				RoomDTO room = mapResultSetToRoom(rs);
				RoomTypeDTO roomType = roomTypeDAO.findById(room.getRoomTypeId());
				room.setRoomType(roomType);
				rooms.add(room);
			}
		}

		return rooms;
	}

	@Override
	public void updateStatus(int roomId, String status) throws SQLException {
		String sql = "UPDATE rooms SET status = ? WHERE room_id = ?";
		
		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			
			stmt.setString(1, status);
			stmt.setInt(2, roomId);
			
			int rowsAffected = stmt.executeUpdate();
			if (rowsAffected == 0) {
				throw new SQLException("Room status update failed, no rows affected.");
			}
		}

	}
}
