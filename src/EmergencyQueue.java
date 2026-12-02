public interface  EmergencyQueue {
    void add(Patient p);
    Patient poll();
    Patient peek();
    boolean updateUrgency(int patientId, int newUrgency);
    Patient remove(int patientId);
    int size();
    boolean isEmpty();
    

    
}
