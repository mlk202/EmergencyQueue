public class SortedListEmergencyQueue implements EmergencyQueue {

    private static class Node {
        Patient data;
        Node next;

        Node(Patient data) {
            this.data = data;
        }
    }

    private Node head;
    private int size;

    public SortedListEmergencyQueue() {
        this.head = null;
        this.size = 0;
    }

    @Override
    public void add(Patient p) {
        Node newNode = new Node(p);

        if (head == null || p.compareTo(head.data) < 0) {
            newNode.next = head;
            head = newNode;
        } else {
            Node current = head;
            while (current.next != null && current.next.data.compareTo(p) <= 0) {
                current = current.next;
            }
            newNode.next = current.next;
            current.next = newNode;
        }
        size++;
    }

    @Override
    public Patient poll() {
        if (isEmpty()) {
            return null;
        }
        Patient top = head.data;
        head = head.next;
        size--;
        return top;
    }

    @Override
    public Patient peek() {
        if (isEmpty()) {
            return null;
        }
        return head.data;
    }

    @Override
    public boolean updateUrgency(int patientId, int newUrgency) {
        if (isEmpty()) {
            return false;
        }

        Patient target = remove(patientId);
        if (target == null) {
            return false;
        }

        target.setUrgency(newUrgency);
        add(target);
        return true;
    }

    @Override
    public Patient remove(int patientId) {
        if (isEmpty()) {
            return null;
        }

        if (head.data.getId() == patientId) {
            Patient removed = head.data;
            head = head.next;
            size--;
            return removed;
        }

        Node current = head;
        while (current.next != null) {
            if (current.next.data.getId() == patientId) {
                Patient removed = current.next.data;
                current.next = current.next.next;
                size--;
                return removed;
            }
            current = current.next;
        }
        return null;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }
}
