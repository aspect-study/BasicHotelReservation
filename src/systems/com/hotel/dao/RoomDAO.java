package systems.com.hotel.dao;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

import systems.com.hotel.dto.RoomDTO;

public interface RoomDAO {
    void add(RoomDTO room) throws SQLException;
    void update(RoomDTO room) throws SQLException;
    RoomDTO findById(int id) throws SQLException;
    RoomDTO findByRoomNumber(String roomNumber) throws SQLException;
    List<RoomDTO> findAll() throws SQLException;
    List<RoomDTO> findAvailable(Date checkIn, Date checkOut) throws SQLException;
    void updateStatus(int roomId, String status) throws SQLException;
}
