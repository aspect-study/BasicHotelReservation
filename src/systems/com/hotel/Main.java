package systems.com.hotel;

import java.sql.SQLException;

import systems.com.hotel.dao.UserDAO;
import systems.com.hotel.dao.implementation.UserDAOImpl;
import systems.com.hotel.dto.UserDTO;

public class Main {

	public static void main(String[] args) throws SQLException {
		
		
		UserDAO userDAO = new UserDAOImpl();
		UserDTO user = userDAO.findByEmail("admin@hotel.com");
		
		System.out.println(user.toString());
		//userDAO = new UserDAOImpl();
		System.out.println(userDAO.verifyCredentials("admin@hotel.com", ""));
		
		UserDTO addUser = new UserDTO();
		addUser.setEmail("user@hotel.com");
		addUser.setFirstName("user1");
		addUser.setLastName("user1");
		addUser.setPassword("user123");
		addUser.setRole("guest");
		userDAO.add(addUser);
	}

}
