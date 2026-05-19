package systems.com.hotel.dao.implementation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import systems.com.hotel.config.DatabaseConnection;
import systems.com.hotel.dao.PaymentDAO;
import systems.com.hotel.dao.ReservationDAO;
import systems.com.hotel.dto.PaymentDTO;

public class PaymentDAOImpl implements PaymentDAO {
    private final ReservationDAO reservationDAO;

    public PaymentDAOImpl(ReservationDAO reservationDAO) {
        this.reservationDAO = reservationDAO;
    }

    @Override
    public PaymentDTO add(PaymentDTO payment) throws SQLException {
        String sql = """
            INSERT INTO payments 
            (reservation_id, amount, payment_date, payment_method, 
             payment_status, transaction_reference) 
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, payment.getReservationId());
            stmt.setDouble(2, payment.getAmount());
            stmt.setTimestamp(3, payment.getPaymentDate());
            stmt.setString(4, payment.getPaymentMethod());
            stmt.setString(5, payment.getPaymentStatus());
            stmt.setString(6, payment.getTransactionReference());

            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    payment.setPaymentId(generatedKeys.getInt(1));
                }
            }

            return findById(payment.getPaymentId());
        }
    }

    @Override
    public void update(PaymentDTO payment) throws SQLException {
        String sql = """
            UPDATE payments 
            SET payment_status = ?, transaction_reference = ? 
            WHERE payment_id = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, payment.getPaymentStatus());
            stmt.setString(2, payment.getTransactionReference());
            stmt.setInt(3, payment.getPaymentId());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Payment update failed, no rows affected.");
            }
        }
    }

    @Override
    public PaymentDTO findById(int id) throws SQLException {
        String sql = "SELECT * FROM payments WHERE payment_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPayment(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<PaymentDTO> findByReservationId(int reservationId) throws SQLException {
        List<PaymentDTO> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE reservation_id = ? ORDER BY payment_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, reservationId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    payments.add(mapResultSetToPayment(rs));
                }
            }
        }
        return payments;
    }

    @Override
    public List<PaymentDTO> findByStatus(String status) throws SQLException {
        List<PaymentDTO> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE payment_status = ? ORDER BY payment_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    payments.add(mapResultSetToPayment(rs));
                }
            }
        }
        return payments;
    }

    private PaymentDTO mapResultSetToPayment(ResultSet rs) throws SQLException {
        PaymentDTO payment = new PaymentDTO();
        payment.setPaymentId(rs.getInt("payment_id"));
        payment.setReservationId(rs.getInt("reservation_id"));
        payment.setAmount(rs.getDouble("amount"));
        payment.setPaymentDate(rs.getTimestamp("payment_date"));
        payment.setPaymentMethod(rs.getString("payment_method"));
        payment.setPaymentStatus(rs.getString("payment_status"));
        payment.setTransactionReference(rs.getString("transaction_reference"));

        // Load related reservation
        payment.setReservation(reservationDAO.findById(payment.getReservationId()));

        return payment;
    }
}