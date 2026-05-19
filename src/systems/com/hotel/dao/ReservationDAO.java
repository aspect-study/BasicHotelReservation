package systems.com.hotel.dao;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

import systems.com.hotel.dto.ReservationDTO;

public interface ReservationDAO {
	
	ReservationDTO add(ReservationDTO reservation) throws SQLException;
	void update(ReservationDTO reservation) throws SQLException;
	ReservationDTO findById(int id) throws SQLException;
	List<ReservationDTO> findByUserId(int userId) throws SQLException;
	List<ReservationDTO> findByDateRange(Date startDate, Date endDate) throws SQLException;
	List<ReservationDTO> findByStatus(String status) throws SQLException;
	boolean isRoomAvailable(int roomId, Date checkIn, Date checkOut)  throws SQLException;
	void cancel(int reservationId)  throws SQLException;
}
