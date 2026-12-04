import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {

    static Scanner scanner = new Scanner(System.in);

    static RoomManager manager = new RoomManager();

    public static void main(String[] args) {

        int choice;

        do {
         displayMenu();

            System.out.print("Enter your choice: ");

            choice = getIntegerInput();

            switch (choice) {

                case 1:
                    addPatient();
                    break;

                case 2:
                    callNextPatient();
                    break;

                case 3:
                    findPatient();
                    break;

                case 4:
                    updatePatient();
                    break;

                case 5:
                    dischargePatient();
                    break;

                case 6:
                    displayAdmittedPatients();
                    break;

                case 7:
                    displayWaitingPatients();
                    break;

                case 8:
                    displayRooms();
                    break;

                case 9:
                    showSortingProcess();
                    break;

                case 10:
                    System.out.println();
                    System.out.println(
                            "Thank you for using the Hospital Admitting System."
                    );
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        } while (choice != 10);

        scanner.close();
    }

    // ==================================
    // MENU
    // ==================================
    public static void displayMenu() {

        System.out.println();
        System.out.println("================================");
        System.out.println("    HOSPITAL ADMITTING SYSTEM");
        System.out.println("================================");

        System.out.println("1. Add Patient");
        System.out.println("2. Call Next Patient");
        System.out.println("3. Find Patient");
        System.out.println("4. Update Patient");
        System.out.println("5. Discharge Patient");
        System.out.println("6. Display Admitted Patients");
        System.out.println("7. Display Waiting Patients");
        System.out.println("8. Display Rooms");
        System.out.println("9. Show Sorting Process");
        System.out.println("10. Exit");
    }

    public static int getIntegerInput() {
        while (true) {
            try {
                int number = scanner.nextInt();
                scanner.nextLine();
                return number;
            } catch (InputMismatchException e) {
                System.out.println("ERROR: Please enter a number only.");
                scanner.nextLine();
            }
        }
    }
   
// ==================================
// CASE 1 - ADD PATIENT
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
        emergencyChoice = getIntegerInput();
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
    // CASE 2 - CALL NEXT PATIENT
    // ==================================
    public static void callNextPatient() {

        manager.processNextPatient(scanner);
    }

    // ==================================
    // CASE 3 - FIND PATIENT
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
    // CASE 4 - UPDATE PATIENT
    // ==================================
    public static void updatePatient() {

        manager.displayPatients();

        System.out.println();
        System.out.println("===== UPDATE PATIENT =====");
        System.out.print("Enter Patient ID: ");

        String patientId = scanner.nextLine();
        Patient patient = manager.findPatientById(patientId);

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

        int emergencyChoice = getIntegerInput();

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

        RoomType preferredRoomType = null;
        if (newLevel == EmergencyLevel.URGENT || newLevel == EmergencyLevel.NON_URGENT) {
            System.out.println();
            System.out.println("Select Room Type:");
            System.out.println("1. Private Room");
            System.out.println("2. Regular Room");
            System.out.print("Enter choice: ");

            int roomChoice = getIntegerInput();
            if (roomChoice == 1) {
                preferredRoomType = RoomType.PRIVATE;
            } else if (roomChoice == 2) {
                preferredRoomType = RoomType.REGULAR;
            } else {
                System.out.println("Invalid room type.");
                return;
            }
        }

        manager.updatePatient(patientId, newLevel, preferredRoomType);
    }

    // ==================================
    // CASE 5 - DISCHARGE PATIENT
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
    // CASE 6 - DISPLAY ADMITTED PATIENTS
    // ==================================
    public static void displayAdmittedPatients() {
        manager.displayPatients();
    }

     // ==================================
    // CASE 7 - SHOW SORTING PROCESS
    // ==================================
    public static void showSortingProcess() {
      manager.showSortingProcess();
    }

    // ==================================
    // CASE 8 - DISPLAY WAITING PATIENTS
    // ==================================
    public static void displayWaitingPatients() {
        manager.displayWaitingList();
    }

    // ==================================
    // CASE 9 - DISPLAY ROOMS
    // ==================================
    public static void displayRooms() {
        manager.displayRooms();
    }

}
