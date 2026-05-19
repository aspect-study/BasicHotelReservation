package systems.com.hotel.dao;

import java.sql.SQLException;
import java.util.List;

import systems.com.hotel.dto.AmenityDTO;

public interface AmenityDAO {
    void add(AmenityDTO amenity) throws SQLException;
    void update(AmenityDTO amenity) throws SQLException;
    void delete(int amenityId) throws SQLException;
    AmenityDTO findById(int id) throws SQLException;
    AmenityDTO findByName(String name) throws SQLException;
    List<AmenityDTO> findAll() throws SQLException;
    List<AmenityDTO> findByRoomType(int roomTypeId) throws SQLException;
    boolean isInUse(int amenityId) throws SQLException;
}