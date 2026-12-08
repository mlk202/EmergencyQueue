import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class PatientDataset {

    private static final String[] PATHS = {"data/patients.csv", "../data/patients.csv"};
    private static final String RESOURCE = "/data/patients.csv";

    private String[] names;
    private String[] complaints;
    private int[] urgencies;
    private int count;

    private PatientDataset() {
        names = new String[64];
        complaints = new String[64];
        urgencies = new int[64];
        count = 0;
    }

    public static PatientDataset load() {
        try {
            for (String path : PATHS) {
                File file = new File(path);
                if (file.exists()) {
                    return read(new BufferedReader(new FileReader(file)));
                }
            }
            InputStream inside = PatientDataset.class.getResourceAsStream(RESOURCE);
            if (inside != null) {
                return read(new BufferedReader(new InputStreamReader(inside)));
            }
        } catch (IOException e) {
            return null;
        }
        return null;
    }

    private static PatientDataset read(BufferedReader reader) throws IOException {
        PatientDataset dataset = new PatientDataset();
        try (reader) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length != 3) {
                    continue;
                }
                try {
                    int urgency = Integer.parseInt(parts[2].trim());
                    if (urgency >= 1 && urgency <= 5) {
                        dataset.addRow(parts[0].trim(), parts[1].trim(), urgency);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return dataset;
    }

    private void addRow(String name, String complaint, int urgency) {
        if (count == names.length) {
            names = grow(names);
            complaints = grow(complaints);
            int[] bigger = new int[urgencies.length * 2];
            for (int i = 0; i < count; i++) {
                bigger[i] = urgencies[i];
            }
            urgencies = bigger;
        }
        names[count] = name;
        complaints[count] = complaint;
        urgencies[count] = urgency;
        count++;
    }

    private static String[] grow(String[] array) {
        String[] bigger = new String[array.length * 2];
        for (int i = 0; i < array.length; i++) {
            bigger[i] = array[i];
        }
        return bigger;
    }

    public int size() {
        return count;
    }

    public Patient createPatient(int row, int id, long arrivalOrder) {
        return new Patient(id, names[row], complaints[row], urgencies[row], arrivalOrder);
    }
}
