import java.util.Comparator;
import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Scanner;

public class RoomManager implements Admittable {
	private PriorityQueue<Patient> patientQueue;
	private Queue<Room> erRooms;
	private Queue<Room> privateRooms;
	private Queue<Room> regularRooms;
	private LinkedList<PatientAdmission> admissions;

	public RoomManager() {
		this.patientQueue = new PriorityQueue<>((p1, p2) -> p1.getEmergencyLevel().compareTo(p2.getEmergencyLevel()));
		this.erRooms = new LinkedList<>();
		this.privateRooms = new LinkedList<>();
		this.regularRooms = new LinkedList<>();
		this.admissions = new LinkedList<>();
		initializeRooms();
	}
	
	private void initializeRooms() {
		for (int i = 1; i <= 5; i++) {
		erRooms.add(new Room( RoomType.ER , "ER-0" + i));
		privateRooms.add(new Room( RoomType.PRIVATE , "PR-0" + i));
		regularRooms.add(new Room( RoomType.REGULAR , "RG-0" + i));
        }
    }

	public void addPatient(Patient patient) {

    	if (patient == null) {
        	System.out.println("ERROR: Patient information cannot be empty.");
        	return;
    	}

    	if (findPatientById(patient.getPatientId()) != null) {
        	System.out.println("ERROR: Patient ID already exists.");
        	return;
    	}

    	patientQueue.add(patient);
    	System.out.println("Patient added successfully.");
	}

	public Patient findPatient(String patientName){
		for(PatientAdmission admission : admissions){
			Patient patient = admission.getPatient();
			if(patient.getFullName().equalsIgnoreCase(patientName)){
				return patient;
			}
		}
	

		for(Patient patient : patientQueue){
			if(patient.getFullName().equalsIgnoreCase(patientName)){
				return patient;
			}
		}
		return null;
	}

	// SEARCH PATIENT BY ID
	public Patient findPatientById(String patientId) {

    	if (patientId == null || patientId.trim().isEmpty()) {
        	return null;
    	}

    	// Check admitted patients
    	for (PatientAdmission admission : admissions) {
        	Patient patient = admission.getPatient();

        	if (patient.getPatientId().equalsIgnoreCase(patientId.trim())) {
            	return patient;
        	}
    	}

    	// Check patients in the waiting list
    	for (Patient patient : patientQueue) {
        	if (patient.getPatientId().equalsIgnoreCase(patientId.trim())) {
            	return patient;
        	}
    	}

    	return null;
	}

	public void updatePatient(String patientId, EmergencyLevel newLevel, RoomType preferredRoomType) {
		Patient patient = findPatientById(patientId);
		if (patient == null) {
			System.out.println("Patient not found.");
			return;
		}

		PatientAdmission patientAdmission = null;
		for (PatientAdmission admission : admissions) {
			if (admission.getPatient() == patient) {
				patientAdmission = admission;
				break;
			}
		}

		if (newLevel == EmergencyLevel.URGENT || newLevel == EmergencyLevel.NON_URGENT) {
			if (preferredRoomType != RoomType.PRIVATE && preferredRoomType != RoomType.REGULAR) {
				System.out.println("Please choose a private or regular room.");
				return;
			}
			patient.setPreferredRoomType(preferredRoomType);

			if (patientAdmission != null && patientAdmission.getRoom().getRoomType() != preferredRoomType) {
				Room newRoom = findAvailableRoom(preferredRoomType);
				if (newRoom == null) {
					patient.setPreferredRoomType(null);
					System.out.println("No available " + preferredRoomType + " room. Patient was not moved.");
					return;
				}
				newRoom.addPatient();
				patientAdmission.getRoom().removePatient();
				patientAdmission.setRoom(newRoom);
			}
		} else {
			patient.setPreferredRoomType(null);
		}

		boolean wasWaiting = patientQueue.remove(patient);
		patient.setEmergencyLevel(newLevel);
		if (wasWaiting) {
			patientQueue.add(patient);
		}

		System.out.println();
		System.out.println("Patient emergency level updated successfully.");
		System.out.println("Patient ID: " + patient.getPatientId());
		System.out.println("Full Name: " + patient.getFullName());
		System.out.println("New Emergency Level: " + patient.getEmergencyLevel());
		if (patient.getPreferredRoomType() != null) {
			System.out.println("Selected Room Type: " + patient.getPreferredRoomType());
		}
	}

	private Room findAvailableRoom(RoomType roomType) {
		Queue<Room> rooms = roomType == RoomType.PRIVATE ? privateRooms : regularRooms;
		for (Room room : rooms) {
			if (room.isAvailable()) {
				return room;
			}
		}
		return null;
	}

	public void dischargePatient(String patientId) {
		PatientAdmission foundAdmission = null;
		for (PatientAdmission admission : admissions) {
			if (admission.getPatient().getPatientId().equals(patientId)) {
				foundAdmission = admission;
				break;
			}
		}

		if(foundAdmission != null){
			Room room = foundAdmission.getRoom();
			room.removePatient();
			foundAdmission.setIsAdmitted(false);
			admissions.remove(foundAdmission);
			System.out.println("Patient discharged successfully.");
			System.out.println("Room " + room.getRoomNumber() + " is now available for new patients.");
			return;
		}

		Patient waitingPatient = null;
		for(Patient patient : patientQueue){
			if(patient.getPatientId().equals(patientId)){
				waitingPatient = patient;
				break;
			}
		}

		if(waitingPatient != null){
			patientQueue.remove(waitingPatient);
			System.out.println("Patient removed from waiting list successfully.");	
		}

		System.out.println("Patient not found.");		 
	}

	public void processNextPatient(Scanner scanner) {
    	if (patientQueue.isEmpty()) {
        	System.out.println("No patients in the waiting list.");
        	return;
    	}

    	Patient nextPatient = patientQueue.poll();

    	System.out.println("\n===== CALLING PATIENT =====");
    	System.out.println("Patient ID: " + nextPatient.getPatientId());
    	System.out.println("Name: " + nextPatient.getFullName());
    	System.out.println("Emergency Level: " + nextPatient.getEmergencyLevel());

    	Room room = findAvailableRoom(nextPatient, scanner);

		if (room == null) {
    		System.out.println("No available room in the selected category.");
    		System.out.println("Patient has been returned to the waiting list.");

    		patientQueue.add(nextPatient);
    		return;
		}
		System.out.println("Patient Successfully Admitted!");
		admitPatientToRoom(nextPatient, room);
	}

	public Room findAvailableRoom(Patient patient, Scanner scanner) {
    	EmergencyLevel level = patient.getEmergencyLevel();

    	if (level == EmergencyLevel.CRITICAL || level == EmergencyLevel.SEVERE) {
        	for (Room room : erRooms) {
            	if (room.isAvailable()) {
                	return room;
            	}
        	}
   		}

	if (level == EmergencyLevel.URGENT || level == EmergencyLevel.NON_URGENT) {
		if (patient.getPreferredRoomType() != null) {
			return findAvailableRoom(patient.getPreferredRoomType());
		}

        	int choice;

        	while (true) {
            	System.out.println("\n===== CHOOSE A ROOM =====");
            	System.out.println("1. Private Room");
            	System.out.println("2. Regular Room");
            	System.out.print("Enter choice: ");

            	if (scanner.hasNextInt()) {
                	choice = scanner.nextInt();
                	scanner.nextLine();

                	if (choice == 1 || choice == 2) {
                    	break;
                	}
            	} else {
                	scanner.nextLine();
            	}

            	System.out.println("Invalid choice. Please select 1 or 2.");
        	}

        	if (choice == 1) {
            	for (Room room : privateRooms) {
                	if (room.isAvailable()) {
                    	return room;
                	}
           		}
        	} else {
            	for (Room room : regularRooms) {
                	if (room.isAvailable()) {
                    	return room;
                	}
            	}
        	}
    	}

    	return null;
	}

	public void admitPatientToRoom(Patient patient, Room room){
		if(!room.addPatient()){
			System.out.println("Room is full. Cannot admit patient.");
			patientQueue.add(patient);
			return;
		}
		
		PatientAdmission admission = new PatientAdmission(patient, room);
		admissions.add(admission);

		System.out.println();
		System.out.println("Room Number: " + room.getRoomNumber());
		System.out.println("Room Type: " + room.getRoomType());
		System.out.println("Occupancy: " + room.getCurrentPatients() + "/" + room.getCapacity());
	}
	
	public void showSortingProcess() {
    	System.out.println();
    	System.out.println("========================================");
    	System.out.println("       PATIENT SORTING PROCESS");
    	System.out.println("========================================");

    	if (patientQueue.isEmpty()) {
        	System.out.println("No patients in the waiting queue.");
        	return;
    	}

    /*
     * BEFORE SORTING
     */
    	System.out.println();
    	System.out.println("----- BEFORE SORTING -----");
	
		for (Patient patient : patientQueue) {
			System.out.println("Patient ID: " + patient.getPatientId() + " | Full Name: " + patient.getFullName() + " | Emergency Level: " + patient.getEmergencyLevel());
    	}
    /*
     * SORT BY EMERGENCY LEVEL
     */
    	PriorityQueue<Patient> urgencyQueue = new PriorityQueue<>(Comparator.comparingInt((Patient p) ->p.getEmergencyLevel().ordinal())); 

    	urgencyQueue.addAll(patientQueue);

    	System.out.println();
    	System.out.println("----- SORTED BY URGENCY -----");

    	while (!urgencyQueue.isEmpty()) {
        	Patient patient = urgencyQueue.poll();
        	System.out.println("Emergency Level: " + patient.getEmergencyLevel() + " | Patient ID: " + patient.getPatientId() + " | Full Name: " + patient.getFullName());
    	}
    /*
     * SORT BY PATIENT ID
     */
    	PriorityQueue<Patient> idQueue = new PriorityQueue<>(Comparator.comparing(Patient::getPatientId));

    	idQueue.addAll(patientQueue);

    	System.out.println();
    	System.out.println("----- SORTED BY PATIENT ID -----");
 
    	while (!idQueue.isEmpty()) { 

        	Patient patient = idQueue.poll();

        	System.out.println("Patient ID: " + patient.getPatientId() + " | Full Name: " + patient.getFullName() + " | Emergency Level: " + patient.getEmergencyLevel());
    	}
    /*
     * FINAL TWO-LEVEL SORTING
     */
    	PriorityQueue<Patient> finalQueue = new PriorityQueue<>(Comparator.comparingInt((Patient p) ->p.getEmergencyLevel().ordinal()).thenComparing(Patient::getPatientId));

    	finalQueue.addAll(patientQueue);

    	System.out.println();
    	System.out.println("----- FINAL SORTING -----");
    	System.out.println("Primary: Emergency Level");
    	System.out.println("Secondary: Patient ID");

    	while (!finalQueue.isEmpty()) {
			Patient patient = finalQueue.poll();
			System.out.println("Emergency Level: " + patient.getEmergencyLevel() + " | Patient ID: " + patient.getPatientId()+ " | Full Name: "+ patient.getFullName());
    	}
	}
	@Override
	public void admitPatient(Patient patient) {
		addPatient(patient);
	} 
	
	public void displayPatients(){
		System.out.println();
		System.out.println("===== ADMITTED PATIENTS =====");
		if(admissions.isEmpty()){
			System.out.println("No admitted patients.");
		}else{
			for(PatientAdmission admission : admissions){
				System.out.println(admission.getAdmissionInfo());
				System.out.println("-----------------------------");
			}
		}
	}

	public void displayWaitingList(){
		System.out.println();
		System.out.println("===== WAITING LIST =====");
		if(patientQueue.isEmpty()){
			System.out.println("No patients in the waiting list.");
		}else{
			for(Patient patient : patientQueue){
				System.out.println("Patient ID: " + patient.getPatientId());
				System.out.println("Name: " + patient.getFullName());
				System.out.println("Emergency Level: " + patient.getEmergencyLevel());
				System.out.println("-----------------------------");
			}
		}
	}
	
	public void displayRooms(){
		System.out.println();
		System.out.println("===== ROOMS =====");
		if(erRooms.isEmpty() && privateRooms.isEmpty() && regularRooms.isEmpty()){
			System.out.println("No rooms available.");
		}else{
			System.out.println("ER Rooms:");
			for(Room room : erRooms){
				System.out.println("Room Number: " + room.getRoomNumber());
				System.out.println("Capacity: " + room.getCapacity());
				System.out.println("Current Patients: " + room.getCurrentPatients());
				System.out.println("-----------------------------");
			}
			System.out.println("Private Rooms:");
			for(Room room : privateRooms){
				System.out.println("Room Number: " + room.getRoomNumber());
				System.out.println("Capacity: " + room.getCapacity());
				System.out.println("Current Patients: " + room.getCurrentPatients());
				System.out.println("-----------------------------");
			}
			System.out.println("Regular Rooms:");
			for(Room room : regularRooms){
				System.out.println("Room Number: " + room.getRoomNumber());
				System.out.println("Capacity: " + room.getCapacity());
				System.out.println("Current Patients: " + room.getCurrentPatients());
				System.out.println("-----------------------------");
			}
		}
	}
}
