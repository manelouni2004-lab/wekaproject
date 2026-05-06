package miniprojet;

import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class Util {
	static final String IMAGES_PATH = "data/train-images.idx3-ubyte";
	static final String LABELS_PATH = "data/train-labels.idx1-ubyte";


    // ─────────────────────────────────────────────
    // a. Créer chiffres.txt
    // ─────────────────────────────────────────────
    public static void createTextFile(int n) throws IOException {
        DataInputStream imgStream = new DataInputStream(
            new BufferedInputStream(new FileInputStream(IMAGES_PATH)));
        DataInputStream lblStream = new DataInputStream(
            new BufferedInputStream(new FileInputStream(LABELS_PATH)));

        // Lire headers MNIST
        imgStream.readInt(); // magic number
        int totalImages = imgStream.readInt();
        imgStream.readInt(); // rows
        imgStream.readInt(); // cols

        lblStream.readInt(); // magic number
        int totalLabels = lblStream.readInt();

        // Lire toutes les données en mémoire
        byte[] labels = new byte[totalLabels];
        lblStream.readFully(labels);

        byte[][] images = new byte[totalImages][784];
        for (int i = 0; i < totalImages; i++) {
            imgStream.readFully(images[i]);
        }

        imgStream.close();
        lblStream.close();

        int count3 = 0, count5 = 0;
        BufferedWriter writer = new BufferedWriter(
            new FileWriter("data/chiffres.txt"));

        for (int i = 0; i < totalImages && (count3 < n || count5 < n); i++) {
            int label = labels[i] & 0xFF;

            if (label == 3 && count3 < n) {
                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < 784; j++) {
                    sb.append(images[i][j] & 0xFF).append(",");
                }
                sb.append("trois");
                writer.write(sb.toString());
                writer.newLine();
                count3++;
            } else if (label == 5 && count5 < n) {
                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < 784; j++) {
                    sb.append(images[i][j] & 0xFF).append(",");
                }
                sb.append("cinq");
                writer.write(sb.toString());
                writer.newLine();
                count5++;
            }
        }

        writer.close();
        System.out.println("✅ chiffres.txt créé avec " + n + 
                           " trois et " + n + " cinq.");
    }

    // ─────────────────────────────────────────────
    // b. Image PNG → Fichier texte
    // ─────────────────────────────────────────────
    public static void imageToFile(String nomImage) throws IOException {
        BufferedImage img = ImageIO.read(new File(nomImage));
        String nomFichier = nomImage.replace(".png", ".txt");
        BufferedWriter writer = new BufferedWriter(new FileWriter(nomFichier));

        StringBuilder sb = new StringBuilder();
        for (int y = 0; y < 28; y++) {
            for (int x = 0; x < 28; x++) {
                int rgb = img.getRGB(x, y);
                int gray = (rgb >> 16) & 0xFF;
                sb.append(gray);
                if (!(y == 27 && x == 27)) sb.append(",");
            }
        }

        writer.write(sb.toString());
        writer.close();
        System.out.println("✅ Fichier texte créé : " + nomFichier);
    }

    // ─────────────────────────────────────────────
    // c. Fichier texte → Image PNG
    // ─────────────────────────────────────────────
    public static void fileToImage(String nomFichier) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(nomFichier));
        String line = reader.readLine();
        reader.close();

        String[] values = line.split(",");
        BufferedImage img = new BufferedImage(28, 28, 
            BufferedImage.TYPE_BYTE_GRAY);

        for (int y = 0; y < 28; y++) {
            for (int x = 0; x < 28; x++) {
                int intensity = Integer.parseInt(values[y * 28 + x].trim());
                int rgb = (intensity << 16) | (intensity << 8) | intensity;
                img.setRGB(x, y, rgb);
            }
        }

        String nomImage = nomFichier.replace(".txt", ".png");
        ImageIO.write(img, "png", new File(nomImage));
        System.out.println("✅ Image créée : " + nomImage);
    }

    // ─────────────────────────────────────────────
    // d. Fichier texte → Excel
    // ─────────────────────────────────────────────
    public static void createExcelFile(String nomFichier) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Chiffres");

        // En-tête
        Row header = sheet.createRow(0);
        for (int i = 0; i < 784; i++) {
            header.createCell(i).setCellValue("pixel_" + i);
        }
        header.createCell(784).setCellValue("label");

        // Données
        BufferedReader reader = new BufferedReader(new FileReader(nomFichier));
        String line;
        int rowNum = 1;

        while ((line = reader.readLine()) != null) {
            String[] parts = line.split(",");
            Row row = sheet.createRow(rowNum++);
            for (int i = 0; i < parts.length; i++) {
                if (i < 784) {
                    row.createCell(i).setCellValue(
                        Integer.parseInt(parts[i].trim()));
                } else {
                    row.createCell(i).setCellValue(parts[i].trim());
                }
            }
        }
        public static void extractImage(int index, String outputPath) throws IOException {
            DataInputStream imgStream = new DataInputStream(
                new BufferedInputStream(new FileInputStream(IMAGES_PATH)));
            
            imgStream.readInt(); // magic
            imgStream.readInt(); // total
            imgStream.readInt(); // rows
            imgStream.readInt(); // cols
            
            // Sauter les images précédentes
            imgStream.skipBytes(index * 784);
            
            // Lire l'image
            byte[] pixels = new byte[784];
            imgStream.readFully(pixels);
            imgStream.close();
            
            // Créer l'image PNG
            BufferedImage img = new BufferedImage(28, 28, BufferedImage.TYPE_BYTE_GRAY);
            for (int y = 0; y < 28; y++) {
                for (int x = 0; x < 28; x++) {
                    int intensity = pixels[y * 28 + x] & 0xFF;
                    int rgb = (intensity << 16) | (intensity << 8) | intensity;
                    img.setRGB(x, y, rgb);
                }
            }
            
            ImageIO.write(img, "png", new File(outputPath));
            System.out.println("✅ Image extraite : " + outputPath);
        }
        reader.close();

        String nomExcel = nomFichier.replace(".txt", ".xlsx");
        FileOutputStream fos = new FileOutputStream(nomExcel);
        workbook.write(fos);
        fos.close();
        workbook.close();
        System.out.println("✅ Excel créé : " + nomExcel);
    }
}
    

    // ─────────────────────────────────────────────