import java.util.Scanner;

public class Main {

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== EMERGENCY ROOM PATIENT MANAGEMENT SYSTEM ===");
        System.out.println("Select data structure implementation:");
        System.out.println("1 - HeapEmergencyQueue (Min-Heap)");
        System.out.println("2 - SortedListEmergencyQueue (Sorted Linked List)");

        int typeChoice = readInt(scanner, "Your choice (1 or 2): ");

        EmergencyQueue queue;
        if (typeChoice == 2) {
            queue = new SortedListEmergencyQueue();
            System.out.println(">> SortedListEmergencyQueue initialized.");
        } else {
            queue = new HeapEmergencyQueue(10);
            System.out.println(">> HeapEmergencyQueue initialized.");
        }

        int nextId = 1;
        long arrivalCounter = 1;

        queue.add(new Patient(nextId++, "Ali Yilmaz", "Cut finger", 4, arrivalCounter++));
        queue.add(new Patient(nextId++, "Ayse Kaya", "Chest pain", 1, arrivalCounter++));
        queue.add(new Patient(nextId++, "Can Demir", "Broken arm", 3, arrivalCounter++));
        System.out.println(">> 3 sample patients added to the queue.");

        while (true) {
            System.out.println("\n--- MENU (Waiting Patients: " + queue.size() + ") ---");
            System.out.println("1. Add New Patient");
            System.out.println("2. View Most Urgent Patient (Peek)");
            System.out.println("3. Call Next Patient for Treatment (Poll)");
            System.out.println("4. Update Patient Urgency");
            System.out.println("5. Remove Patient from Queue");
            System.out.println("6. Run Performance Benchmark");
            System.out.println("7. Load Patients from Dataset (data/patients.csv)");
            System.out.println("0. Exit");

            int choice = readInt(scanner, "Select an option: ");

            switch (choice) {
                case 1:
                    System.out.print("Patient Name: ");
                    String name = scanner.nextLine();
                    System.out.print("Complaint: ");
                    String complaint = scanner.nextLine();
                    int urgency = readInt(scanner, "Urgency Level (1: Most Urgent - 5: Least Urgent): ");

                    try {
                        Patient p = new Patient(nextId, name, complaint, urgency, arrivalCounter);
                        queue.add(p);
                        nextId++;
                        arrivalCounter++;
                        System.out.println("Added: " + p);
                    } catch (IllegalArgumentException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;

                case 2:
                    Patient next = queue.peek();
                    if (next == null) {
                        System.out.println("No patients waiting in the queue.");
                    } else {
                        System.out.println("Next most urgent patient: " + next);
                    }
                    break;

                case 3:
                    Patient called = queue.poll();
                    if (called == null) {
                        System.out.println("No patients waiting in the queue.");
                    } else {
                        System.out.println("Called for treatment: " + called);
                    }
                    break;

                case 4:
                    int updateId = readInt(scanner, "Patient ID to update: ");
                    int newUrgency = readInt(scanner, "New Urgency Level (1-5): ");

                    try {
                        boolean updated = queue.updateUrgency(updateId, newUrgency);
                        if (updated) {
                            System.out.println("Patient #" + updateId + " urgency updated.");
                        } else {
                            System.out.println("Patient with ID #" + updateId + " not found.");
                        }
                    } catch (IllegalArgumentException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;

                case 5:
                    int removeId = readInt(scanner, "Patient ID to remove: ");

                    Patient removed = queue.remove(removeId);
                    if (removed != null) {
                        System.out.println("Removed from queue: " + removed);
                    } else {
                        System.out.println("Patient with ID #" + removeId + " not found.");
                    }
                    break;

                case 6:
                    Benchmark.runBenchmark();
                    break;

                case 7:
                    PatientDataset dataset = PatientDataset.load();
                    if (dataset == null) {
                        System.out.println("Dataset file data/patients.csv not found.");
                        break;
                    }
                    int howMany = readInt(scanner, "How many patients to load (1-" + dataset.size() + "): ");
                    if (howMany < 1 || howMany > dataset.size()) {
                        System.out.println("Please enter a number between 1 and " + dataset.size() + ".");
                        break;
                    }
                    for (int i = 0; i < howMany; i++) {
                        queue.add(dataset.createPatient(i, nextId, arrivalCounter));
                        nextId++;
                        arrivalCounter++;
                    }
                    System.out.println(howMany + " patients loaded. Next patient: " + queue.peek());
                    break;

                case 0:
                    System.out.println("Exiting system...");
                    scanner.close();
                    return;

                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }
}