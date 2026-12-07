public class Main {
    public static void main(String[] args) throws Exception {
        EmergencyQueue queue = new HeapEmergencyQueue(2);

        queue.add(new Patient(1, "Ali", "cut finger", 4, 1));
        queue.add(new Patient(2, "Ayse", "chest pain", 1, 2));
        queue.add(new Patient(3, "Can", "broken arm", 4, 3));
        queue.add(new Patient(4, "Deniz", "high fever", 2, 4));

        System.out.println("Siradaki en acil (peek): " + queue.peek());

        
        queue.updateUrgency(1, 1);
        System.out.println("Guncelleme sonrasi en acil (peek): " + queue.peek());

        
        System.out.println("Cikarilan hasta: " + queue.remove(3));

        System.out.println("\n--- Muayene Sirasi ---");
        while (!queue.isEmpty()) {
            System.out.println(queue.poll());
        }
    }
}