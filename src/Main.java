public class Main {
    public static void main(String[] args) {

        HeapEmergencyQueue queue = new HeapEmergencyQueue(10);

        queue.add(new Patient(1, "Ali", "cut finger", 4, 1));
        queue.add(new Patient(2, "Ayse", "chest pain", 1, 2));
        queue.add(new Patient(3, "Can", "broken arm", 3, 3));
        queue.add(new Patient(4, "Elif", "headache", 4, 4));

        System.out.println("Patients in queue: " + queue.size());
        System.out.println("Next patient: " + queue.peek());

        while (!queue.isEmpty()) {
            System.out.println("Calling: " + queue.poll());
        }
    }
}