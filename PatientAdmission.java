public class PatientAdmission{
    private Patient patient;
    private Room room;
    private Boolean isAdmitted;

    public PatientAdmission(Patient patient, Room room) {
        this.isAdmitted = true;
        this.patient = patient;
        this.room = room;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public Boolean getIsAdmitted() {
        return isAdmitted;
    }

    public void setIsAdmitted(Boolean isAdmitted) {
        this.isAdmitted = isAdmitted;
    }

    public String getAdmissionInfo(){
        return "Patient ID: " + patient.getPatientId() + "\nPatient: " + patient.getFullName() + "\nRoom: " + room.getRoomNumber() + "\nRoom Type: " + room.getRoomType() + "\nCapacity: " + room.getCapacity() + "\nCurrent Patients: " + room.getCurrentPatients() + "\nAdmitted: " + isAdmitted;
    }
}