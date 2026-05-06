package miniprojet;

import weka.classifiers.bayes.NaiveBayes;
import weka.classifiers.trees.RandomForest;
import weka.classifiers.Evaluation;
import weka.core.Instances;
import weka.core.converters.ConverterUtils.DataSource;

public class MLClassifier {

    public static void main(String[] args) throws Exception {

        // 1. Créer chiffres.txt avec 400 trois + 400 cinq
        System.out.println("=== Création des données ===");
        Util.createTextFile(400);

        // 2. Créer le fichier ARFF
        ArffGenerator.createArff("data/chiffres.txt", "data/traindata.arff");

        // 3. Charger les données
        DataSource source = new DataSource("data/traindata.arff");
        Instances data = source.getDataSet();
        data.setClassIndex(data.numAttributes() - 1);
        System.out.println("✅ Données : " + data.numInstances() + 
                           " instances chargées");

        // ─────────────────────────────────
        // 4. Naïve Bayes
        // ─────────────────────────────────
        System.out.println("\n=== Naïve Bayes ===");
        NaiveBayes nb = new NaiveBayes();
        nb.buildClassifier(data);

        Evaluation evalNB = new Evaluation(data);
        evalNB.crossValidateModel(nb, data, 10, new java.util.Random(1));
        System.out.println("Précision : " + 
            String.format("%.2f", evalNB.pctCorrect()) + "%");
        System.out.println(evalNB.toMatrixString(
            "=== Matrice de confusion NB ==="));

        // ─────────────────────────────────
        // 5. Random Forest
        // ─────────────────────────────────
        System.out.println("\n=== Random Forest ===");
        RandomForest rf = new RandomForest();
        rf.setNumIterations(50);
        rf.buildClassifier(data);

        Evaluation evalRF = new Evaluation(data);
        evalRF.crossValidateModel(rf, data, 10, new java.util.Random(1));
        System.out.println("Précision : " + 
            String.format("%.2f", evalRF.pctCorrect()) + "%");
        System.out.println(evalRF.toMatrixString(
            "=== Matrice de confusion RF ==="));
    }
}