import java.util.Random;

public class Benchmark {

    public static void runBenchmark() {
        int[] testSizes = {1000, 10000, 50000};
        Random rand = new Random(42);
        PatientDataset dataset = PatientDataset.load();

        System.out.println("\n=========================================================================================");
        System.out.println("                      PERFORMANCE BENCHMARK COMPARISON (ms)");
        System.out.println(dataset != null
                ? "Test data: " + dataset.size() + " realistic patients from data/patients.csv"
                : "Test data: random patients (data/patients.csv not found)");
        System.out.println("=========================================================================================");
        System.out.printf("%-10s | %-12s | %-12s | %-12s | %-12s | %-12s | %-12s%n",
                "Size (N)", "Heap Add", "List Add", "Heap Poll", "List Poll", "Heap Upd", "List Upd");
        System.out.println("-----------------------------------------------------------------------------------------");

        for (int n : testSizes) {
            Patient[] patientsForHeap = new Patient[n];
            Patient[] patientsForList = new Patient[n];
            int[] updateIds = new int[n / 5];
            int[] updateUrgencies = new int[n / 5];

            for (int i = 0; i < n; i++) {
                if (dataset != null) {
                    int row = rand.nextInt(dataset.size());
                    patientsForHeap[i] = dataset.createPatient(row, i + 1, i + 1);
                    patientsForList[i] = dataset.createPatient(row, i + 1, i + 1);
                } else {
                    int urgency = rand.nextInt(5) + 1;
                    patientsForHeap[i] = new Patient(i + 1, "Patient-" + (i + 1), "Symptom", urgency, i + 1);
                    patientsForList[i] = new Patient(i + 1, "Patient-" + (i + 1), "Symptom", urgency, i + 1);
                }
            }

            for (int i = 0; i < n / 5; i++) {
                updateIds[i] = rand.nextInt(n) + 1;
                updateUrgencies[i] = rand.nextInt(5) + 1;
            }

            EmergencyQueue heapQueue = new HeapEmergencyQueue(n);
            long t1 = System.nanoTime();
            for (Patient p : patientsForHeap) {
                heapQueue.add(p);
            }
            long t2 = System.nanoTime();
            for (int i = 0; i < updateIds.length; i++) {
                heapQueue.updateUrgency(updateIds[i], updateUrgencies[i]);
            }
            long t3 = System.nanoTime();
            while (!heapQueue.isEmpty()) {
                heapQueue.poll();
            }
            long t4 = System.nanoTime();

            EmergencyQueue listQueue = new SortedListEmergencyQueue();
            long t5 = System.nanoTime();
            for (Patient p : patientsForList) {
                listQueue.add(p);
            }
            long t6 = System.nanoTime();
            for (int i = 0; i < updateIds.length; i++) {
                listQueue.updateUrgency(updateIds[i], updateUrgencies[i]);
            }
            long t7 = System.nanoTime();
            while (!listQueue.isEmpty()) {
                listQueue.poll();
            }
            long t8 = System.nanoTime();

            double heapAddMs = (t2 - t1) / 1_000_000.0;
            double heapUpdMs = (t3 - t2) / 1_000_000.0;
            double heapPollMs = (t4 - t3) / 1_000_000.0;

            double listAddMs = (t6 - t5) / 1_000_000.0;
            double listUpdMs = (t7 - t6) / 1_000_000.0;
            double listPollMs = (t8 - t7) / 1_000_000.0;

            System.out.printf("%-10d | %-12.3f | %-12.3f | %-12.3f | %-12.3f | %-12.3f | %-12.3f%n",
                    n, heapAddMs, listAddMs, heapPollMs, listPollMs, heapUpdMs, listUpdMs);
        }
        System.out.println("=========================================================================================");
        System.out.println("Correctness check (both structures return the same order): "
                + (sameOrderCheck(2000) ? "PASSED" : "FAILED") + "\n");
    }

    private static boolean sameOrderCheck(int n) {
        Random rand = new Random(7);
        EmergencyQueue heapQueue = new HeapEmergencyQueue(n);
        EmergencyQueue listQueue = new SortedListEmergencyQueue();

        for (int i = 1; i <= n; i++) {
            int urgency = rand.nextInt(5) + 1;
            heapQueue.add(new Patient(i, "Patient-" + i, "Symptom", urgency, i));
            listQueue.add(new Patient(i, "Patient-" + i, "Symptom", urgency, i));
        }
        for (int i = 0; i < n / 5; i++) {
            int id = rand.nextInt(n) + 1;
            int urgency = rand.nextInt(5) + 1;
            heapQueue.updateUrgency(id, urgency);
            listQueue.updateUrgency(id, urgency);
        }
        for (int i = 0; i < n / 10; i++) {
            int id = rand.nextInt(n) + 1;
            heapQueue.remove(id);
            listQueue.remove(id);
        }

        if (heapQueue.size() != listQueue.size()) {
            return false;
        }
        while (!heapQueue.isEmpty()) {
            if (heapQueue.poll().getId() != listQueue.poll().getId()) {
                return false;
            }
        }
        return true;
    }
}
