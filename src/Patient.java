public class Patient implements Comparable<Patient> {
    private int id;
    private String name;
    private String complaint;
    private int urgency;
    private long arrivalOrder;

    public Patient(int id, String name, String complaint, int urgency, long arrivalOrder) {
        if (urgency < 1 || urgency > 5) {
            throw new IllegalArgumentException("Urgency must be between 1 and 5");
        }

        this.id = id;
        this.name = name;
        this.complaint = complaint;
        this.urgency = urgency;
        this.arrivalOrder = arrivalOrder;

    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getComplaint() {
        return complaint;
    }

    public int getUrgency() {
        return urgency;
    }

    public long getArrivalOrder() {
        return arrivalOrder;
    }

    public void setUrgency(int urgency) {
        if (urgency < 1 || urgency > 5) {
            throw new IllegalArgumentException("Urgency must be between 1 and 5");
        }
        this.urgency = urgency;
    }

    @Override

    public int compareTo(Patient other) {

        if (this.urgency != other.urgency) {
            return Integer.compare(this.urgency, other.urgency);
        }
        return Long.compare(this.arrivalOrder, other.arrivalOrder);

    }

    @Override
    public String toString() {
        return "#" + id + " " + name + " [urgency: " + urgency + "] " + complaint;
    }

}