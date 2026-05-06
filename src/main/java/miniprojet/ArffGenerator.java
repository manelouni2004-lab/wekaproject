package miniprojet;

import java.io.*;

public class ArffGenerator {

    public static void createArff(String txtFile, String arffFile) 
            throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(txtFile));
        BufferedWriter writer = new BufferedWriter(new FileWriter(arffFile));

        // En-tête ARFF
        writer.write("@relation chiffres\n\n");
        for (int i = 0; i < 784; i++) {
            writer.write("@attribute pixel_" + i + " NUMERIC\n");
        }
        writer.write("@attribute label {trois,cinq}\n\n");
        writer.write("@data\n");

        // Copier les données
        String line;
        while ((line = reader.readLine()) != null) {
            writer.write(line + "\n");
        }

        reader.close();
        writer.close();
        System.out.println("✅ Fichier ARFF créé : " + arffFile);
    }
}