package systems.com.hotel.dto;

import java.sql.Timestamp;

public class ReviewDTO {
    private int reviewId;
    private int reservationId;
    private int rating;
    private String comment;
    private Timestamp reviewDate;
    
    // References to related objects
    private ReservationDTO reservation;
    private UserDTO user; // For convenience in displaying reviewer info

    public ReviewDTO() {
        this.reviewDate = new Timestamp(System.currentTimeMillis());
    }

    public ReviewDTO(int reservationId, int rating, String comment) {
        this();
        this.reservationId = reservationId;
        this.rating = rating;
        this.comment = comment;
    }

    // Getters and Setters
    public int getReviewId() {
        return reviewId;
    }

    public void setReviewId(int reviewId) {
        this.reviewId = reviewId;
    }

    public int getReservationId() {
        return reservationId;
    }

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Timestamp getReviewDate() {
        return reviewDate;
    }

    public void setReviewDate(Timestamp reviewDate) {
        this.reviewDate = reviewDate;
    }

    public ReservationDTO getReservation() {
        return reservation;
    }

    public void setReservation(ReservationDTO reservation) {
        this.reservation = reservation;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    @Override
    public String toString() {
        return String.format("Review #%d: Rating: %d/5 - %s", 
            reviewId, rating, comment);
    }
}
