package systems.com.hotel.dao;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import systems.com.hotel.dto.ReviewDTO;

public interface ReviewDAO {

	/**
	 * Creates a new review in the database.
	 * 
	 * @param review The review to be added
	 * @throws SQLException if database operation fails
	 * @throws IllegalArgumentException if review rating is invalid
	 */
	void add(ReviewDTO review) throws SQLException;

	/**
	 * Updates an existing review in the database.
	 * 
	 * @param review The review to be updated
	 * @throws SQLException if database operation fails
	 * @throws IllegalArgumentException if review not found or rating is invalid
	 */
	void update(ReviewDTO review) throws SQLException;

	/**
	 * Deletes a review from the database.
	 * 
	 * @param reviewId The ID of the review to delete
	 * @throws SQLException if database operation fails
	 */
	void delete(int reviewId) throws SQLException;

	/**
	 * Finds a review by its ID.
	 * 
	 * @param reviewId The ID of the review to find
	 * @return ReviewDTO object if found, null otherwise
	 * @throws SQLException if database operation fails
	 */
	ReviewDTO findById(int reviewId) throws SQLException;

	/**
	 * Finds all reviews for a specific reservation.
	 * 
	 * @param reservationId The reservation ID to search for
	 * @return List of reviews for the reservation
	 * @throws SQLException if database operation fails
	 */
	List<ReviewDTO> findByReservation(int reservationId) throws SQLException;

	/**
	 * Finds all reviews by a specific user.
	 * 
	 * @param userId The user ID to search for
	 * @return List of reviews by the user
	 * @throws SQLException if database operation fails
	 */
	List<ReviewDTO> findByUser(int userId) throws SQLException;

	/**
	 * Finds all reviews for a specific room type.
	 * 
	 * @param roomTypeId The room type ID to search for
	 * @return List of reviews for the room type
	 * @throws SQLException if database operation fails
	 */
	List<ReviewDTO> findByRoomType(int roomTypeId) throws SQLException;

	/**
	 * Retrieves all reviews from the database.
	 * 
	 * @return List of all reviews
	 * @throws SQLException if database operation fails
	 */
	List<ReviewDTO> findAll() throws SQLException;

	/**
	 * Calculates the average rating for a specific room type.
	 * 
	 * @param roomTypeId The room type ID to calculate average for
	 * @return Average rating for the room type
	 * @throws SQLException if database operation fails
	 */
	double getAverageRatingByRoomType(int roomTypeId) throws SQLException;

	/**
	 * Checks if a user has already reviewed a specific reservation.
	 * 
	 * @param reservationId The reservation ID to check
	 * @return true if user has already reviewed, false otherwise
	 * @throws SQLException if database operation fails
	 */
	boolean hasUserReviewed(int reservationId) throws SQLException;

	/**
	 * Finds reviews within a specific date range.
	 * 
	 * @param startDate Beginning of the date range
	 * @param endDate End of the date range
	 * @return List of reviews within the date range
	 * @throws SQLException if database operation fails
	 */
	List<ReviewDTO> findByDateRange(Date startDate, Date endDate) throws SQLException;

	/**
	 * Gets the total number of reviews for a room type.
	 * 
	 * @param roomTypeId The room type ID to count reviews for
	 * @return Total number of reviews
	 * @throws SQLException if database operation fails
	 */
	int getReviewCountByRoomType(int roomTypeId) throws SQLException;

	/**
	 * Gets reviews filtered by rating.
	 * 
	 * @param rating The rating to filter by
	 * @return List of reviews with the specified rating
	 * @throws SQLException if database operation fails
	 */
	List<ReviewDTO> findByRating(int rating) throws SQLException;

	/**
	 * Gets the most recent reviews up to a specified limit.
	 * 
	 * @param limit Maximum number of reviews to return
	 * @return List of most recent reviews
	 * @throws SQLException if database operation fails
	 */
	List<ReviewDTO> findMostRecent(int limit) throws SQLException;

	/**
	 * Gets distribution of ratings for a room type.
	 * 
	 * @param roomTypeId The room type ID to analyze
	 * @return Map of rating (1-5) to count of reviews
	 * @throws SQLException if database operation fails
	 */
	Map<Integer, Integer> getRatingDistribution(int roomTypeId) throws SQLException;
}
