package systems.com.hotel.dto;

import java.util.Objects;

public class RoomTypeAmenityDTO {
    private int roomTypeId;
    private int amenityId;
    
    // References to related objects for convenience
    private RoomTypeDTO roomType;
    private AmenityDTO amenity;

    public RoomTypeAmenityDTO() {
    }

    public RoomTypeAmenityDTO(int roomTypeId, int amenityId) {
        this.roomTypeId = roomTypeId;
        this.amenityId = amenityId;
    }

    // Getters and Setters
    public int getRoomTypeId() {
        return roomTypeId;
    }

    public void setRoomTypeId(int roomTypeId) {
        this.roomTypeId = roomTypeId;
    }

    public int getAmenityId() {
        return amenityId;
    }

    public void setAmenityId(int amenityId) {
        this.amenityId = amenityId;
    }

    public RoomTypeDTO getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomTypeDTO roomType) {
        this.roomType = roomType;
    }

    public AmenityDTO getAmenity() {
        return amenity;
    }

    public void setAmenity(AmenityDTO amenity) {
        this.amenity = amenity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RoomTypeAmenityDTO that = (RoomTypeAmenityDTO) o;
        return roomTypeId == that.roomTypeId && amenityId == that.amenityId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(roomTypeId, amenityId);
    }
}
