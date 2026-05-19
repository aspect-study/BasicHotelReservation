package systems.com.hotel.dto;

import java.util.Objects;

public class AmenityDTO {
    private int amenityId;
    private String name;
    private String description;

    public AmenityDTO() {
    }

    public AmenityDTO(String name, String description) {
        this.name = name;
        this.description = description;
    }

    // Getters and Setters
    public int getAmenityId() {
        return amenityId;
    }

    public void setAmenityId(int amenityId) {
        this.amenityId = amenityId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AmenityDTO that = (AmenityDTO) o;
        return amenityId == that.amenityId && 
               Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(amenityId, name);
    }

    @Override
    public String toString() {
        return "AmenityDTO{" +
               "amenityId=" + amenityId +
               ", name='" + name + '\'' +
               ", description='" + description + '\'' +
               '}';
    }
}