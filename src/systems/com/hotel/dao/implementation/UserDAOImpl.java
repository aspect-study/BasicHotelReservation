package systems.com.hotel.dao.implementation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import systems.com.hotel.config.DatabaseConnection;
import systems.com.hotel.dao.UserDAO;
import systems.com.hotel.dto.UserDTO;

public class UserDAOImpl implements UserDAO {

	@Override
	public void add(UserDTO user) throws SQLException {
		String sql = 
				"""
				INSERT INTO 
				users 
				(email, password_hash, first_name, last_name, role) 
				VALUES 
				(?, ? , ?, ?, ?); 
				""";
		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement ps = 
						conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, user.getEmail());
			ps.setString(2, user.getPassword());
			ps.setString(3, user.getFirstName());
			ps.setString(4, user.getLastName());
			ps.setString(5, user.getRole());

			ps.executeUpdate();

			try(ResultSet key = ps.getGeneratedKeys()) {
				if (key.next()) {
					user.setUserId(key.getInt(1));
				}
			}
		}
	}

	@Override
	public UserDTO findByEmail(String email) throws SQLException {
		String sql = "SELECT * FROM users WHERE email = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setString(1, email);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapResultSetToUserDTO(rs);
				}
			}
		}
		return null;
	}

	@Override
	public boolean verifyCredentials(String email, String password) throws SQLException {
		UserDTO user = findByEmail(email);
		if (user != null && user.isActive()) {
			return user.getPassword().equals(password);
		}
		return false;
	}

	private UserDTO mapResultSetToUserDTO(ResultSet rs) throws SQLException {

		UserDTO user = new UserDTO(
				rs.getInt("user_id"), 
				rs.getString("email"), 
				rs.getString("password_hash"), 
				rs.getString("first_name"), 
				rs.getString("last_name"),
				rs.getString("role"), 
				rs.getBoolean("active"));

		return user;
	}

	@Override
	public void update(UserDTO user) throws SQLException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void delete(int userId) throws SQLException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public UserDTO findById(int userId) throws SQLException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<UserDTO> findAll() throws SQLException {
		// TODO Auto-generated method stub
		return null;
	}

}
