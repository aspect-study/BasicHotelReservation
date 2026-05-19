package systems.com.hotel.dao.implementation;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import systems.com.hotel.config.DatabaseConnection;
import systems.com.hotel.dao.ReservationDAO;
import systems.com.hotel.dao.ReviewDAO;
import systems.com.hotel.dao.UserDAO;
import systems.com.hotel.dto.ReservationDTO;
import systems.com.hotel.dto.ReviewDTO;
import systems.com.hotel.dto.UserDTO;

public class ReviewDAOImpl implements ReviewDAO {
	private final ReservationDAO reservationDAO;
	private final UserDAO userDAO;

	public ReviewDAOImpl(ReservationDAO reservationDAO, UserDAO userDAO) {
		this.reservationDAO = reservationDAO;
		this.userDAO = userDAO;
	}

	@Override
	public void add(ReviewDTO review) throws SQLException {
		validateReview(review);

		String sql = """
				    INSERT INTO reviews 
				    (reservation_id, rating, comment, review_date) 
				    VALUES (?, ?, ?, ?)
				""";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			stmt.setInt(1, review.getReservationId());
			stmt.setInt(2, review.getRating());
			stmt.setString(3, review.getComment());
			stmt.setTimestamp(4, review.getReviewDate());

			stmt.executeUpdate();

			try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
				if (generatedKeys.next()) {
					review.setReviewId(generatedKeys.getInt(1));
				}
			}
		}
	}

	@Override
	public void update(ReviewDTO review) throws SQLException {
		validateReview(review);

		String sql = """
				    UPDATE reviews 
				    SET rating = ?, comment = ? 
				    WHERE review_id = ?
				""";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, review.getRating());
			stmt.setString(2, review.getComment());
			stmt.setInt(3, review.getReviewId());

			int rowsAffected = stmt.executeUpdate();
			if (rowsAffected == 0) {
				throw new SQLException("Review update failed, no rows affected.");
			}
		}
	}

	@Override
	public void delete(int reviewId) throws SQLException {
		String sql = "DELETE FROM reviews WHERE review_id = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, reviewId);

			int rowsAffected = stmt.executeUpdate();
			if (rowsAffected == 0) {
				throw new SQLException("Review deletion failed, no rows affected.");
			}
		}
	}

	@Override
	public ReviewDTO findById(int reviewId) throws SQLException {
		String sql = "SELECT * FROM reviews WHERE review_id = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, reviewId);

			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					return mapResultSetToReview(rs);
				}
			}
		}
		return null;
	}

	@Override
	public List<ReviewDTO> findByReservation(int reservationId) throws SQLException {
		List<ReviewDTO> reviews = new ArrayList<>();
		String sql = "SELECT * FROM reviews WHERE reservation_id = ? ORDER BY review_date DESC";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, reservationId);

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					reviews.add(mapResultSetToReview(rs));
				}
			}
		}
		return reviews;
	}

	@Override
	public List<ReviewDTO> findByUser(int userId) throws SQLException {
		List<ReviewDTO> reviews = new ArrayList<>();
		String sql = """
				    SELECT r.* FROM reviews r 
				    JOIN reservations res ON r.reservation_id = res.reservation_id 
				    WHERE res.user_id = ? 
				    ORDER BY r.review_date DESC
				""";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, userId);

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					reviews.add(mapResultSetToReview(rs));
				}
			}
		}
		return reviews;
	}

	@Override
	public List<ReviewDTO> findByRoomType(int roomTypeId) throws SQLException {
		List<ReviewDTO> reviews = new ArrayList<>();
		String sql = """
				    SELECT r.* FROM reviews r 
				    JOIN reservations res ON r.reservation_id = res.reservation_id 
				    JOIN rooms rm ON res.room_id = rm.room_id 
				    WHERE rm.room_type_id = ? 
				    ORDER BY r.review_date DESC
				""";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, roomTypeId);

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					reviews.add(mapResultSetToReview(rs));
				}
			}
		}
		return reviews;
	}

	@Override
	public List<ReviewDTO> findByDateRange(Date startDate, Date endDate) throws SQLException {
		List<ReviewDTO> reviews = new ArrayList<>();
		String sql = "SELECT * FROM reviews WHERE review_date BETWEEN ? AND ? ORDER BY review_date DESC";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setDate(1, startDate);
			stmt.setDate(2, endDate);

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					reviews.add(mapResultSetToReview(rs));
				}
			}
		}
		return reviews;
	}

	@Override
	public List<ReviewDTO> findByRating(int rating) throws SQLException {
		List<ReviewDTO> reviews = new ArrayList<>();
		String sql = "SELECT * FROM reviews WHERE rating = ? ORDER BY review_date DESC";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, rating);

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					reviews.add(mapResultSetToReview(rs));
				}
			}
		}
		return reviews;
	}

	@Override
	public List<ReviewDTO> findMostRecent(int limit) throws SQLException {
		List<ReviewDTO> reviews = new ArrayList<>();
		String sql = "SELECT * FROM reviews ORDER BY review_date DESC LIMIT ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, limit);

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					reviews.add(mapResultSetToReview(rs));
				}
			}
		}
		return reviews;
	}

	@Override
	public List<ReviewDTO> findAll() throws SQLException {
		List<ReviewDTO> reviews = new ArrayList<>();
		String sql = "SELECT * FROM reviews ORDER BY review_date DESC";

		try (Connection conn = DatabaseConnection.getConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {

			while (rs.next()) {
				reviews.add(mapResultSetToReview(rs));
			}
		}
		return reviews;
	}

	@Override
	public double getAverageRatingByRoomType(int roomTypeId) throws SQLException {
		String sql = """
				    SELECT AVG(r.rating) as avg_rating 
				    FROM reviews r 
				    JOIN reservations res ON r.reservation_id = res.reservation_id 
				    JOIN rooms rm ON res.room_id = rm.room_id 
				    WHERE rm.room_type_id = ?
				""";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, roomTypeId);

			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					return rs.getDouble("avg_rating");
				}
			}
		}
		return 0.0;
	}

	@Override
	public int getReviewCountByRoomType(int roomTypeId) throws SQLException {
		String sql = """
				    SELECT COUNT(*) as review_count 
				    FROM reviews r 
				    JOIN reservations res ON r.reservation_id = res.reservation_id 
				    JOIN rooms rm ON res.room_id = rm.room_id 
				    WHERE rm.room_type_id = ?
				""";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, roomTypeId);

			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					return rs.getInt("review_count");
				}
			}
		}
		return 0;
	}

	@Override
	public Map<Integer, Integer> getRatingDistribution(int roomTypeId) throws SQLException {
		Map<Integer, Integer> distribution = new HashMap<>();
		String sql = """
				    SELECT r.rating, COUNT(*) as count 
				    FROM reviews r 
				    JOIN reservations res ON r.reservation_id = res.reservation_id 
				    JOIN rooms rm ON res.room_id = rm.room_id 
				    WHERE rm.room_type_id = ? 
				    GROUP BY r.rating
				""";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, roomTypeId);

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					distribution.put(rs.getInt("rating"), rs.getInt("count"));
				}
			}
		}
		return distribution;
	}

	@Override
	public boolean hasUserReviewed(int reservationId) throws SQLException {
		String sql = "SELECT 1 FROM reviews WHERE reservation_id = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, reservationId);

			try (ResultSet rs = stmt.executeQuery()) {
				return rs.next();
			}
		}
	}

	private ReviewDTO mapResultSetToReview(ResultSet rs) throws SQLException {
		ReviewDTO review = new ReviewDTO();
		review.setReviewId(rs.getInt("review_id"));
		review.setReservationId(rs.getInt("reservation_id"));
		review.setRating(rs.getInt("rating"));
		review.setComment(rs.getString("comment"));
		review.setReviewDate(rs.getTimestamp("review_date"));

		// Load related reservation and user
		ReservationDTO reservation = reservationDAO.findById(review.getReservationId());
		review.setReservation(reservation);

		if (reservation != null) {
			UserDTO user = userDAO.findById(reservation.getUserId());
			review.setUser(user);
		}

		return review;
	}

	private void validateReview(ReviewDTO review) throws SQLException {
		if (review == null) {
			throw new IllegalArgumentException("Review cannot be null");
		}

		if (review.getRating() < 1 || review.getRating() > 5) {
			throw new IllegalArgumentException("Rating must be between 1 and 5");
		}

		if (review.getComment() != null && review.getComment().length() > 1000) {
			throw new IllegalArgumentException("Comment length cannot exceed 1000 characters");
		}

		ReservationDTO reservation = reservationDAO.findById(review.getReservationId());
		if (reservation == null) {
			throw new SQLException("Referenced reservation does not exist");
		}
	}
}