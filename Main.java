import java.util.Scanner;

public class Main {

    static Scanner scanner = new Scanner(System.in);

    static RoomManager manager = new RoomManager();

    public static void main(String[] args) {

        int choice;

        do {
         displayMenu();

            System.out.print("Enter your choice: ");

            choice = scanner.nextInt();

            scanner.nextLine();

            switch (choice) {

                case 1:
                    addRoom();
                    break;

                case 2:
                    addPatient();
                    break;

                case 3:
                    callNextPatient();
                    break;

                case 4:
                    findPatient();
                    break;

                case 5:
                    updatePatient();
                    break;

                case 6:
                    dischargePatient();
                    break;

                case 7:
                    displayAdmittedPatients();
                    break;

                case 8:
                    manager.showSortingProcess();
                    break;

                case 9:
                    displayWaitingPatients();
                    break;

                case 10:
                    displayRooms();
                    break;

                case 11:
                    System.out.println();
                    System.out.println(
                            "Thank you for using "
                            + "the Hospital Admitting System.");
                    break;

                default:
                    System.out.println();
                    System.out.println(
                            "Invalid choice.");
            }

        } while (choice != 11);

        scanner.close();
    }

    // ==================================
    // MENU
    // ==================================
    public static void displayMenu() {

        System.out.println();

        System.out.println("================================");
        System.out.println("HOSPITAL ADMITTING SYSTEM");
        System.out.println("================================");
        System.out.println("1. Add Room");
        System.out.println("2. Add Patient");
        System.out.println("3. Call Next Patient");
        System.out.println("4. Find Patient");
        System.out.println("5. Update Patient");
        System.out.println("6. Discharge Patient");
        System.out.println("7. Display Admitted Patients");
        System.out.println("8. Show Sorting Process");
        System.out.println("9. Display Waiting Patients");
        System.out.println("10. Display Rooms");
        System.out.println("11. Exit");
    }

    // ==================================
    // CASE 1 - ADD ROOM
    // ==================================
    public static void addRoom() {
        RoomType roomType;
        System.out.println();

        System.out.println("===== ADD ROOM =====");
        System.out.println("Select Room Type:");
        System.out.println("1. ER");
        System.out.println("2. PRIVATE");
        System.out.println("3. REGULAR");
        System.out.print("Enter choice: ");

        int roomChoice = scanner.nextInt();
        scanner.nextLine();
         if (roomChoice == 1) {
            roomType = RoomType.ER;
        } else if (roomChoice == 2) {
            roomType = RoomType.PRIVATE;
        } else if (roomChoice == 3) {
            roomType = RoomType.REGULAR;
        } else {
            System.out.println("Invalid room type.");
            return;
        }

        System.out.println();
        
        System.out.print("Enter Room Number: ");

        String roomNumber = scanner.nextLine();

        Room room = new Room(roomType, roomNumber);
        manager.addRoom(room);
        System.out.println("Room Capacity: "+ room.getCapacity());
    }
   
// ==================================
// CASE 2 - ADD PATIENT
// ==================================
public static void addPatient() {
    System.out.println();
    System.out.println("===== ADD PATIENT =====");

    System.out.print("Enter Patient ID: ");
    String patientId = scanner.nextLine().trim();

    if (patientId.isEmpty()) {
        System.out.println("ERROR: Patient ID cannot be blank.");
        return;
    }

    if (manager.findPatientById(patientId) != null) {
        System.out.println("ERROR: Patient ID already exists.");
        return;
    }

    String firstName;
    while (true) {
        System.out.print("Enter First Name: ");
        firstName = scanner.nextLine().trim();

        if (!firstName.isEmpty()) {
            break;
        }

        System.out.println("ERROR: First name cannot be blank. Please try again.");
    }

    String lastName;
    while (true) {
        System.out.print("Enter Last Name: ");
        lastName = scanner.nextLine().trim();

        if (!lastName.isEmpty()) {
            break;
        }

        System.out.println("ERROR: Last name cannot be blank. Please try again.");
    }

    System.out.println();
    System.out.println("Select The Number for Emergency Level:");
    System.out.println("1. CRITICAL");
    System.out.println("2. SEVERE");
    System.out.println("3. URGENT");
    System.out.println("4. NON_URGENT");
    System.out.print("Enter choice: ");

    int emergencyChoice;

    try {
        emergencyChoice = scanner.nextInt();
        scanner.nextLine();

    } catch (java.util.InputMismatchException e) {
        System.out.println("ERROR: Please enter a number only.");
        scanner.nextLine();
        return;
    }

    EmergencyLevel emergencyLevel;

    if (emergencyChoice == 1) {
        emergencyLevel = EmergencyLevel.CRITICAL;
    } else if (emergencyChoice == 2) {
        emergencyLevel = EmergencyLevel.SEVERE;
    } else if (emergencyChoice == 3) {
        emergencyLevel = EmergencyLevel.URGENT;
    } else if (emergencyChoice == 4) {
        emergencyLevel = EmergencyLevel.NON_URGENT;
    } else {
        System.out.println("ERROR: Invalid emergency level.");
        return;
    }

    Patient patient = new Patient(
        firstName, lastName, patientId, emergencyLevel
    );

    manager.addPatient(patient);
}


    // ==================================
    // CASE 3 - CALL NEXT PATIENT
    // ==================================
    public static void callNextPatient() {

        manager.processNextPatient(scanner);
    }

    // ==================================
    // CASE 4 - FIND PATIENT
    // ==================================
    public static void findPatient() {

        System.out.println();

        System.out.println( "===== FIND PATIENT =====");

        System.out.print("Enter Patient Name: ");
        String searchName = scanner.nextLine();

        Patient found = manager.findPatient( searchName);

        if (found != null) {
            System.out.println();
            System.out.println(found.getInfo());
        } else {
            System.out.println("Patient not found.");
        }
    }

    // ==================================
    // CASE 5 - UPDATE PATIENT
    // ==================================
    public static void updatePatient() {

        manager.displayPatients();

        System.out.println();
        System.out.println("===== UPDATE PATIENT =====");
        System.out.print("Enter Patient ID: ");

        String patientId = scanner.nextLine();
        Patient patient = manager.findPatient(patientId);

        if (patient == null) {
            System.out.println("Patient not found.");
            return;
        }

        System.out.println();
        System.out.println("Select Emergency Level:");
        System.out.println("1. CRITICAL");
        System.out.println("2. SEVERE");
        System.out.println("3. URGENT");
        System.out.println("4. NON_URGENT");
        System.out.print("Enter choice: ");

        int emergencyChoice = scanner.nextInt();
        scanner.nextLine();

        EmergencyLevel newLevel;
        if (emergencyChoice == 1) {
            newLevel = EmergencyLevel.CRITICAL;
        } else if (emergencyChoice == 2) {
            newLevel = EmergencyLevel.SEVERE;
        } else if (emergencyChoice == 3) {
            newLevel = EmergencyLevel.URGENT;
        } else if (emergencyChoice == 4) {
            newLevel = EmergencyLevel.NON_URGENT;
        } else {
            System.out.println("Invalid emergency level.");
            return;
        }

        patient.setEmergencyLevel(newLevel);

        System.out.println();
        System.out.println("Patient emergency level updated successfully.");
        System.out.println("Patient ID: " + patient.getPatientId());
        System.out.println("Full Name: " + patient.getFullName());
        System.out.println("New Emergency Level: " + patient.getEmergencyLevel());
    }

    // ==================================
    // CASE 6 - DISCHARGE PATIENT
    // ==================================
    public static void dischargePatient() {

        manager.displayPatients();

        System.out.println();
        System.out.println("===== DISCHARGE PATIENT =====");
        System.out.print( "Enter Patient ID: ");
        String dischargeId = scanner.nextLine();

        System.out.println();
        System.out.println("Are you sure you want to Discharge this patient? (Yes/No) ");
        String confimation = scanner.nextLine();

        if(confimation.equalsIgnoreCase("Yes")){
            manager.dischargePatient( dischargeId);
        } else if(confimation.equalsIgnoreCase("No")){
            System.out.println("Discharge request has been cancelled.");
        } else {
            System.out.println("Invalid input!. Discharge cancelled.");
        }
    }

    // ==================================
    // CASE 7 - DISPLAY ADMITTED PATIENTS
    // ==================================
    public static void displayAdmittedPatients() {

        manager.displayPatients();
    }

     // ==================================
    // CASE 8 - SHOW SORTING PROCESS
    // ==================================
    public static void showSortingProcess() {

      manager.showSortingProcess();
    }

    // ==================================
    // CASE 9 - DISPLAY WAITING PATIENTS
    // ==================================
    public static void displayWaitingPatients() {

        manager.displayWaitingList();
    }

    // ==================================
    // CASE 10 - DISPLAY ROOMS
    // ==================================
    public static void displayRooms() {

        manager.displayRooms();
    }

}
