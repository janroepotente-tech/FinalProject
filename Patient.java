
public class Patient extends Person {
    private String patientId;
    private EmergencyLevel emergencyLevel;
    private RoomType preferredRoomType;

    public Patient(String firstName, String lastName, String patientId, EmergencyLevel emergencyLevel) {
        super(firstName, lastName);
        this.patientId = patientId;
        this.emergencyLevel = emergencyLevel;
    }

    public String getPatientId() {
        return patientId;
    }

     public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public EmergencyLevel getEmergencyLevel() {
        return emergencyLevel;
    }

    public void setEmergencyLevel(EmergencyLevel emergencyLevel) {
        this.emergencyLevel = emergencyLevel;
    }

    public RoomType getPreferredRoomType() {
        return preferredRoomType;
    }

    public void setPreferredRoomType(RoomType preferredRoomType) {
        this.preferredRoomType = preferredRoomType;
    }
    
    @Override
    public String getInfo() {
        String fullName = getFirstName() + " " + getLastName();
        return "Patient ID: " + patientId
                + "\nName: " + fullName
                + "\nEmergency level: " + emergencyLevel;
    }
}
