
public class Room {

    private String roomNumber;
    private RoomType roomType;
    private int capacity;
    private int currentPatients;

    public Room(RoomType roomType, String roomNumber) {
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        if (roomType == RoomType.ER) {
			capacity = 5;
		} else if (roomType == RoomType.PRIVATE) {
		 capacity = 1;
		} else {
			capacity = 4;
        }
		 currentPatients = 0;
		}

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getCurrentPatients() {
        return currentPatients;
    }

    public void setCurrentPatients(int currentPatients) {
        this.currentPatients = currentPatients;
    }

    public boolean isAvailable() {
        return currentPatients < capacity;
    }

    public boolean addPatient() {
        if (currentPatients < capacity) {
            currentPatients++;
            return true;
        }
        return false;
    }

    public boolean removePatient() {
        if (currentPatients > 0) {
            currentPatients--;
            return true;
        }
        return false;
    }

    public String getRoomInfo() {
        return "Room Number: " + roomNumber + ", Type: " + roomType + ", Capacity: " + capacity + ", Current Patients: " + currentPatients;
    }
}
