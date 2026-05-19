package systems.com.hotel.dao;

import java.sql.SQLException;
import java.util.List;

import systems.com.hotel.dto.PaymentDTO;

public interface PaymentDAO {
    PaymentDTO add(PaymentDTO payment) throws SQLException;
    void update(PaymentDTO payment) throws SQLException;
    PaymentDTO findById(int id) throws SQLException;
    List<PaymentDTO> findByReservationId(int reservationId) throws SQLException;
    List<PaymentDTO> findByStatus(String status) throws SQLException;
}
