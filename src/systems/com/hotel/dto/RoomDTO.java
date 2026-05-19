package systems.com.hotel.dto;

public class RoomDTO {
	
	private int roomId;
	private String roomNumber;
	private int roomTypeId;
	private String status;
	private RoomTypeDTO roomType; // For joined queries

	public RoomDTO(String roomNumber, int roomTypeId) {
		this.roomNumber = roomNumber;
		this.roomTypeId = roomTypeId;
		this.status = "available";
	}

	// Getters and Setters
	public int getRoomId() {
		return roomId;
	}

	public void setRoomId(int roomId) {
		this.roomId = roomId;
	}

	public String getRoomNumber() {
		return roomNumber;
	}

	public void setRoomNumber(String roomNumber) {
		this.roomNumber = roomNumber;
	}

	public int getRoomTypeId() {
		return roomTypeId;
	}

	public void setRoomTypeId(int roomTypeId) {
		this.roomTypeId = roomTypeId;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public RoomTypeDTO getRoomType() {
		return roomType;
	}

	public void setRoomType(RoomTypeDTO roomType) {
		this.roomType = roomType;
	}

	@Override
	public String toString() {
		return String.format("Room %s - %s", roomNumber, status);
	}
	
}