package systems.com.hotel.dto;

import java.sql.Timestamp;

public class PaymentDTO {
    private int paymentId;
    private int reservationId;
    private double amount;
    private Timestamp paymentDate;
    private String paymentMethod;
    private String paymentStatus;
    private String transactionReference;
    private ReservationDTO reservation; // Reference to reservation

    public PaymentDTO() {
        this.paymentStatus = "pending";
        this.paymentDate = new Timestamp(System.currentTimeMillis());
    }

    // Getters and setters
    public int getPaymentId() { return paymentId; }
    public void setPaymentId(int paymentId) { this.paymentId = paymentId; }

    public int getReservationId() { return reservationId; }
    public void setReservationId(int reservationId) { this.reservationId = reservationId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public Timestamp getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Timestamp paymentDate) { this.paymentDate = paymentDate; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String transactionReference) { 
        this.transactionReference = transactionReference; 
    }

    public ReservationDTO getReservation() { return reservation; }
    public void setReservation(ReservationDTO reservation) { this.reservation = reservation; }
}
