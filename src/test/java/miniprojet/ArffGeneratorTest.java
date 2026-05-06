package miniprojet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour ArffGenerator.
 * Lance avec : mvn test
 */
public class ArffGeneratorTest {

    @Test
    void testArffHeaderIsValid(@TempDir Path tempDir) throws IOException {
        // Préparer un mini fichier texte (2 lignes)
        File txtFile = tempDir.resolve("chiffres.txt").toFile();
        try (BufferedWriter w = new BufferedWriter(new FileWriter(txtFile))) {
            // 784 pixels + label
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 784; i++) sb.append("0,");
            sb.append("trois");
            w.write(sb.toString()); w.newLine();
            sb = new StringBuilder();
            for (int i = 0; i < 784; i++) sb.append("255,");
            sb.append("cinq");
            w.write(sb.toString()); w.newLine();
        }

        File arffFile = tempDir.resolve("test.arff").toFile();
        ArffGenerator.createArff(txtFile.getAbsolutePath(), arffFile.getAbsolutePath());

        assertTrue(arffFile.exists(), "Le fichier ARFF doit être créé");

        String content = new String(java.nio.file.Files.readAllBytes(arffFile.toPath()));
        assertTrue(content.contains("@relation chiffres"), "Doit contenir @relation");
        assertTrue(content.contains("@attribute pixel_0"), "Doit contenir pixel_0");
        assertTrue(content.contains("@attribute label {trois,cinq}"), "Doit contenir l'attribut label");
        assertTrue(content.contains("@data"), "Doit contenir @data");
        assertTrue(content.contains("trois"), "Doit contenir des données");
    }
}
