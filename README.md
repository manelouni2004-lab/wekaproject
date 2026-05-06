# MNIST Digit Classifier — Mini-Projet ML

Classification des chiffres manuscrits MNIST (**3 vs 5**) avec **Weka** et export **Excel** via Apache POI.

## Structure du projet

```
miniprojet/
├── pom.xml
├── README.md
├── data/                          ← Placer ici les fichiers MNIST + fichiers générés
│   ├── train-images.idx3-ubyte    ← À télécharger (voir ci-dessous)
│   ├── train-labels.idx1-ubyte    ← À télécharger (voir ci-dessous)
│   ├── chiffres.txt               ← Généré par Util.createTextFile()
│   └── traindata.arff             ← Généré par ArffGenerator.createArff()
└── src/
    ├── main/java/miniprojet/
    │   ├── MLClassifier.java      ← Point d'entrée principal (Naïve Bayes + Random Forest)
    │   ├── ArffGenerator.java     ← Convertit chiffres.txt → traindata.arff (format Weka)
    │   ├── Util.java              ← Lecture MNIST, image↔texte, export Excel
    │   └── Test.java              ← Smoke-test rapide
    └── test/java/miniprojet/      ← Tests JUnit 5 (à compléter)
```

## Prérequis

| Outil | Version minimale |
|-------|-----------------|
| Java JDK | 11+ |
| Maven | 3.8+ |

## 1 — Télécharger les données MNIST

Les fichiers binaires MNIST doivent être placés dans le dossier `data/` :

```
http://yann.lecun.com/exdb/mnist/train-images-idx3-ubyte.gz
http://yann.lecun.com/exdb/mnist/train-labels-idx1-ubyte.gz
```

Décompresser et renommer :

```bash
gunzip train-images-idx3-ubyte.gz  →  data/train-images.idx3-ubyte
gunzip train-labels-idx1-ubyte.gz  →  data/train-labels.idx1-ubyte
```

> **Note :** Le projet filtre uniquement les chiffres `3` (→ `trois`) et `5` (→ `cinq`).

## 2 — Compiler le projet

```bash
mvn clean package
```

Cela produit deux JARs dans `target/` :
- `mnist-classifier-1.0-SNAPSHOT.jar` — classes uniquement
- `mnist-classifier-1.0-SNAPSHOT-jar-with-dependencies.jar` — fat JAR exécutable

## 3 — Exécuter

### Pipeline complet (Naïve Bayes + Random Forest)

```bash
java -jar target/mnist-classifier-1.0-SNAPSHOT-jar-with-dependencies.jar
```

Ou directement via Maven :

```bash
mvn exec:java -Dexec.mainClass="miniprojet.MLClassifier"
```

### Smoke-test rapide (10 exemples)

```bash
mvn exec:java -Dexec.mainClass="miniprojet.Test"
```

## 4 — Ce que fait le pipeline

1. **`Util.createTextFile(400)`** — Lit les fichiers MNIST binaires et extrait 400 images de `3` et 400 images de `5`, les écrit dans `data/chiffres.txt` (784 pixels + label par ligne).
2. **`ArffGenerator.createArff(...)`** — Convertit `chiffres.txt` en `data/traindata.arff` (format Weka).
3. **Naïve Bayes** — Entraîné et évalué par validation croisée 10-fold.
4. **Random Forest (50 arbres)** — Idem.
5. Affiche la précision et la matrice de confusion pour chaque modèle.

## 5 — Dépendances Maven

| Bibliothèque | Version | Usage |
|---|---|---|
| `weka-stable` | 3.8.6 | NaiveBayes, RandomForest, Evaluation, DataSource |
| `poi-ooxml` | 5.2.3 | Export `.xlsx` (`Util.createExcelFile`) |
| `junit-jupiter` | 5.10.0 | Tests unitaires |

## 6 — Aller plus loin

- Ajouter d'autres classifieurs Weka (`J48`, `SMO`, `IBk`…)
- Tester sur les chiffres `0`–`9` en étendant `ArffGenerator`
- Ajouter de vrais tests JUnit dans `src/test/java/miniprojet/`
- Utiliser `Util.imageToFile()` / `Util.fileToImage()` pour tester sur vos propres images PNG 28×28
