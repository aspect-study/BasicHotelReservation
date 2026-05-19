package systems.com.hotel.dao;

import java.sql.SQLException;
import java.util.List;

import systems.com.hotel.dto.RoomTypeDTO;

public interface RoomTypeDAO {
	
	void add(RoomTypeDTO roomType) throws SQLException;
	void update(RoomTypeDTO roomType) throws SQLException;
	RoomTypeDTO findById(int roomTypeId) throws SQLException;
	List<RoomTypeDTO> findAll() throws SQLException;
	void delete(int id) throws SQLException;
	
}
