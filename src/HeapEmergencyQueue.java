public class HeapEmergencyQueue implements EmergencyQueue{

    private Patient [] heap;
    private int size;
    private int capacity;
    public HeapEmergencyQueue(int capacity){
        this.capacity = capacity;
        this.size = 0;
        this.heap = new Patient[capacity];
    }

    @Override
    public void add(Patient p) {
    if (size == capacity) {
        resize();
    }
    heap[size] = p;
    size++;
    siftUp(size - 1);
        
    }

    @Override
    public Patient poll() {
        
        throw new UnsupportedOperationException("Unimplemented method 'poll'");
    }

    @Override
    public Patient peek() {
       
        throw new UnsupportedOperationException("Unimplemented method 'peek'");
    }

    @Override
    public boolean updateUrgency(int patientId, int newUrgency) {
        
        throw new UnsupportedOperationException("Unimplemented method 'updateUrgency'");
    }

    @Override
    public Patient remove(int patientId) {
        
        throw new UnsupportedOperationException("Unimplemented method 'remove'");
    }

    @Override
    public int size() {
        
        throw new UnsupportedOperationException("Unimplemented method 'size'");
    }

    @Override
    public boolean isEmpty() {
       
        throw new UnsupportedOperationException("Unimplemented method 'isEmpty'");
    }

    private void resize() {
        capacity = capacity * 2;
        Patient[] newHeap = new Patient[capacity];
        for (int i = 0; i < size; i++) {
            newHeap[i] = heap[i];
        }
        heap = newHeap;
    }


   private void siftUp(int index) {
        while (index > 0) {
            int parentIndex = (index - 1) / 2;
            if (heap[index].compareTo(heap[parentIndex]) < 0) {
                swap(index, parentIndex);
                index = parentIndex;
            } else {
                break;
            }
        }
    }

    private void swap(int i, int j) {
        Patient temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    
    }
}
