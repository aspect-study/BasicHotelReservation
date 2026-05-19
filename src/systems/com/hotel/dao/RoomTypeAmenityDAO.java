package systems.com.hotel.dao;

import java.sql.SQLException;
import java.util.List;

import systems.com.hotel.dto.RoomTypeAmenityDTO;

public interface RoomTypeAmenityDAO {
    void add(RoomTypeAmenityDTO roomTypeAmenity) throws SQLException;
    void addBatch(List<RoomTypeAmenityDTO> roomTypeAmenities) throws SQLException;
    void remove(int roomTypeId, int amenityId) throws SQLException;
    void removeAllByRoomType(int roomTypeId) throws SQLException;
    List<RoomTypeAmenityDTO> findByRoomType(int roomTypeId) throws SQLException;
    List<RoomTypeAmenityDTO> findByAmenity(int amenityId) throws SQLException;
    boolean exists(int roomTypeId, int amenityId) throws SQLException;
    void updateRoomTypeAmenities(int roomTypeId, List<Integer> amenityIds) throws SQLException;
}