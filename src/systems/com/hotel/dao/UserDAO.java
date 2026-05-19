package systems.com.hotel.dao;

import java.sql.SQLException;
import java.util.List;

import systems.com.hotel.dto.UserDTO;

public interface UserDAO {
	
	void add(UserDTO user) throws SQLException;
    void update(UserDTO user) throws SQLException;
    void delete(int userId) throws SQLException;
    UserDTO findById(int userId) throws SQLException;
    UserDTO findByEmail(String email) throws SQLException;
    List<UserDTO> findAll() throws SQLException;
    boolean verifyCredentials(String email, String password) throws SQLException;
	
}
