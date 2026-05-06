package miniprojet;

public class Test {
    public static void main(String[] args) {
        try {
            System.out.println("=== Test createTextFile ===");
            Util.createTextFile(10);
            System.out.println("✅ chiffres.txt créé !");

            System.out.println("=== Test createExcelFile ===");
            Util.createExcelFile(
                "data/chiffres.txt");
            System.out.println("✅ Excel créé !");

        } catch (Exception e) {
            System.out.println("❌ Erreur : " + e.getMessage());
            e.printStackTrace();
        }
    }
}