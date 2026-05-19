package systems.com.hotel.dto;

import java.sql.Date;
import java.util.Objects;

public class RoomPricingDTO {
    private int pricingId;
    private int roomTypeId;
    private Date startDate;
    private Date endDate;
    private double price;
    
    // Reference to related room type
    private RoomTypeDTO roomType;

    public RoomPricingDTO() {
    }

    public RoomPricingDTO(int roomTypeId, Date startDate, Date endDate, double price) {
        this.roomTypeId = roomTypeId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.price = price;
    }

    // Getters and Setters
    public int getPricingId() {
        return pricingId;
    }

    public void setPricingId(int pricingId) {
        this.pricingId = pricingId;
    }

    public int getRoomTypeId() {
        return roomTypeId;
    }

    public void setRoomTypeId(int roomTypeId) {
        this.roomTypeId = roomTypeId;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public RoomTypeDTO getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomTypeDTO roomType) {
        this.roomType = roomType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RoomPricingDTO that = (RoomPricingDTO) o;
        return pricingId == that.pricingId &&
               roomTypeId == that.roomTypeId &&
               Objects.equals(startDate, that.startDate) &&
               Objects.equals(endDate, that.endDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pricingId, roomTypeId, startDate, endDate);
    }

    @Override
    public String toString() {
        return String.format("Room Type %d: $%.2f (%s - %s)", 
                           roomTypeId, price, startDate, endDate);
    }
}
