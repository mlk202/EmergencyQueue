public class Main {
    public static void main(String[] args) throws Exception {
        Patient a = new Patient(1, "Ali", "cut finger", 4, 1);
        Patient b = new Patient(2, "Ayse", "chest pain", 1, 2);
        Patient c = new Patient(3, "Can", "broken arm", 4, 3);

        System.out.println(a);
        System.out.println(b);
        System.out.println(b.compareTo(a));
        System.out.println(a.compareTo(c));
    }
}
