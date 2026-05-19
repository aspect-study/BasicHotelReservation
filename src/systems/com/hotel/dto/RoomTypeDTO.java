package systems.com.hotel.dto;

public class RoomTypeDTO {
	
	private int roomTypeId;
	private String name;
	private double basePrice;
	private int capacity;
	
	public RoomTypeDTO(String name, double basePrice, int capacity) {
		super();
		this.name = name;
		this.basePrice = basePrice;
		this.capacity = capacity;
	}

	public int getRoomTypeId() {
		return roomTypeId;
	}

	public void setRoomTypeId(int roomTypeId) {
		this.roomTypeId = roomTypeId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public double getBasePrice() {
		return basePrice;
	}

	public void setBasePrice(double basePrice) {
		this.basePrice = basePrice;
	}

	public int getCapacity() {
		return capacity;
	}

	public void setCapacity(int capacity) {
		this.capacity = capacity;
	}
}
