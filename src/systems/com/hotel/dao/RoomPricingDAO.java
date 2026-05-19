package systems.com.hotel.dao;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

import systems.com.hotel.dto.RoomPricingDTO;

public interface RoomPricingDAO {
    void add(RoomPricingDTO pricing) throws SQLException;
    void update(RoomPricingDTO pricing) throws SQLException;
    void delete(int pricingId) throws SQLException;
    RoomPricingDTO findById(int id) throws SQLException;
    List<RoomPricingDTO> findByRoomType(int roomTypeId) throws SQLException;
    List<RoomPricingDTO> findByDateRange(Date startDate, Date endDate) throws SQLException;
    List<RoomPricingDTO> findCurrentPricing() throws SQLException;
    double getEffectivePrice(int roomTypeId, Date date) throws SQLException;
    boolean hasOverlappingPricing(int roomTypeId, Date startDate, Date endDate, Integer excludePricingId) throws SQLException;
}