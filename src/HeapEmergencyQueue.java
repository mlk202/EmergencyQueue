public class HeapEmergencyQueue implements EmergencyQueue {

    private Patient[] heap;
    private int size;
    private int capacity;

    public HeapEmergencyQueue(int capacity) {
        if (capacity < 1) {
            capacity = 10;
        }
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
        if (isEmpty()) {
            return null;
        }
        Patient top = heap[0];
        heap[0] = heap[size - 1];
        heap[size - 1] = null;
        size--;
        if (size > 0) {
            siftDown(0);
        }
        return top;
    }

    @Override
    public Patient peek() {
        if (isEmpty()) {
            return null;
        }
        return heap[0];
    }

    @Override
    public boolean updateUrgency(int patientId, int newUrgency) {
        for (int i = 0; i < size; i++) {
            if (heap[i].getId() == patientId) {
                int oldUrgency = heap[i].getUrgency();
                heap[i].setUrgency(newUrgency);

                if (newUrgency < oldUrgency) {
                    siftUp(i);
                } else if (newUrgency > oldUrgency) {
                    siftDown(i);
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public Patient remove(int patientId) {
        for (int i = 0; i < size; i++) {
            if (heap[i].getId() == patientId) {
                Patient removed = heap[i];
                heap[i] = heap[size - 1];
                heap[size - 1] = null;
                size--;

                if (i < size) {
                    int parentIndex = (i - 1) / 2;
                    if (i > 0 && heap[i].compareTo(heap[parentIndex]) < 0) {
                        siftUp(i);
                    } else {
                        siftDown(i);
                    }
                }
                return removed;
            }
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

    private void siftDown(int index) {
        while (true) {
            int left = 2 * index + 1;
            int right = 2 * index + 2;
            int smallest = index;

            if (left < size && heap[left].compareTo(heap[smallest]) < 0) {
                smallest = left;
            }
            if (right < size && heap[right].compareTo(heap[smallest]) < 0) {
                smallest = right;
            }

            if (smallest == index) {
                break;
            }
            swap(index, smallest);
            index = smallest;
        }
    }

    private void swap(int i, int j) {
        Patient temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }
}
