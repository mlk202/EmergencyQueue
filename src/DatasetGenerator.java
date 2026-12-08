import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Random;

public class DatasetGenerator {

    private static final int PATIENT_COUNT = 500;
    private static final long SEED = 2026;
    private static final double[] LEVEL_PERCENT = {0.43, 11.79, 49.97, 32.37, 5.12};

    private static final String[] FIRST_NAMES = {
            "Ahmet", "Mehmet", "Mustafa", "Ali", "Huseyin", "Hasan", "Ibrahim", "Ismail", "Yusuf", "Omer",
            "Murat", "Emre", "Burak", "Can", "Kerem", "Mert", "Baris", "Onur", "Serkan", "Volkan",
            "Kaan", "Efe", "Arda", "Deniz", "Tolga", "Ayse", "Fatma", "Emine", "Hatice", "Zeynep",
            "Elif", "Merve", "Esra", "Busra", "Selin", "Ece", "Gizem", "Derya", "Ozlem", "Seda",
            "Irem", "Melike", "Nur", "Sevgi", "Yasemin", "Ebru", "Pinar", "Cansu", "Dilara", "Asli"
    };

    private static final String[] LAST_NAMES = {
            "Yilmaz", "Kaya", "Demir", "Celik", "Sahin", "Yildiz", "Yildirim", "Ozturk", "Aydin", "Ozdemir",
            "Arslan", "Dogan", "Kilic", "Aslan", "Cetin", "Kara", "Koc", "Kurt", "Ozkan", "Simsek",
            "Polat", "Erdogan", "Gunes", "Aksoy", "Korkmaz", "Tekin", "Acar", "Bulut", "Cakir", "Unal"
    };

    private static final String[][] COMPLAINTS = {
            {"Cardiac arrest", "Severe chest pain with sweating", "Stroke symptoms", "Severe breathing difficulty",
                    "Major trauma from car accident", "Unconscious", "Uncontrolled bleeding", "Anaphylactic reaction"},
            {"Chest pain", "High fever with confusion", "Severe abdominal pain", "Head injury", "Asthma attack",
                    "Drug overdose", "Seizure", "Severe burn", "Suspected heart attack"},
            {"Broken arm", "Abdominal pain", "High fever", "Kidney stone pain", "Deep cut", "Dehydration",
                    "Persistent vomiting", "Back injury", "Broken leg", "Allergic reaction"},
            {"Sprained ankle", "Minor cut", "Ear pain", "Sore throat", "Urinary pain", "Mild fever", "Skin rash",
                    "Twisted wrist", "Eye irritation"},
            {"Cold symptoms", "Prescription refill", "Minor bruise", "Insect bite", "Mild headache",
                    "Wound dressing change", "Cough", "Small splinter"}
    };
    public static void main(String[] args) throws FileNotFoundException {
        Random rand = new Random(SEED);
        int[] counts = levelCounts();
        int[] urgencies = new int[PATIENT_COUNT];
        int index = 0;
        for (int level = 1; level <= 5; level++) {
            for (int i = 0; i < counts[level - 1]; i++) {
                urgencies[index++] = level;
            }
        }
        shuffle(urgencies, rand);

        new File("data").mkdirs();
        try (PrintWriter out = new PrintWriter("data/patients.csv")) {
            out.println("name,complaint,urgency");
            for (int urgency : urgencies) {
                String name = FIRST_NAMES[rand.nextInt(FIRST_NAMES.length)] + " "
                        + LAST_NAMES[rand.nextInt(LAST_NAMES.length)];
                String[] options = COMPLAINTS[urgency - 1];
                String complaint = options[rand.nextInt(options.length)];
                out.println(name + "," + complaint + "," + urgency);
            }
        }
        System.out.println("Created data/patients.csv with " + PATIENT_COUNT + " patients.");
        for (int level = 1; level <= 5; level++) {
            System.out.println("  Level " + level + ": " + counts[level - 1] + " patients");
        }
    }

    private static int[] levelCounts() {
        int[] counts = new int[5];
        double[] remainders = new double[5];
        int total = 0;
        for (int i = 0; i < 5; i++) {
            double exact = PATIENT_COUNT * LEVEL_PERCENT[i] / 100.0;
            counts[i] = (int) exact;
            remainders[i] = exact - counts[i];
            total += counts[i];
        }
        while (total < PATIENT_COUNT) {
            int best = 0;
            for (int i = 1; i < 5; i++) {
                if (remainders[i] > remainders[best]) {
                    best = i;
                }
            }
            counts[best]++;
            remainders[best] = -1;
            total++;
        }
        return counts;
    }

    private static void shuffle(int[] array, Random rand) {
        for (int i = array.length - 1; i > 0; i--) {
            int j = rand.nextInt(i + 1);
            int temp = array[i];
            array[i] = array[j];
            array[j] = temp;
        }
    }
}