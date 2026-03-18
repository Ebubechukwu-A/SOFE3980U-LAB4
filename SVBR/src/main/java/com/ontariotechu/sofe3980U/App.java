package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

public class App {

    static class Metrics {
        String fileName;
        double bce;
        int tp;
        int fp;
        int fn;
        int tn;
        double accuracy;
        double precision;
        double recall;
        double f1Score;
        double aucRoc;

        Metrics(String fileName, double bce, int tp, int fp, int fn, int tn,
                double accuracy, double precision, double recall, double f1Score, double aucRoc) {
            this.fileName = fileName;
            this.bce = bce;
            this.tp = tp;
            this.fp = fp;
            this.fn = fn;
            this.tn = tn;
            this.accuracy = accuracy;
            this.precision = precision;
            this.recall = recall;
            this.f1Score = f1Score;
            this.aucRoc = aucRoc;
        }
    }

    static class PredictionPoint {
        int yTrue;
        double yPredicted;

        PredictionPoint(int yTrue, double yPredicted) {
            this.yTrue = yTrue;
            this.yPredicted = yPredicted;
        }
    }

    public static void main(String[] args) {
        Metrics model1 = evaluateModel("model_1.csv");
        Metrics model2 = evaluateModel("model_2.csv");
        Metrics model3 = evaluateModel("model_3.csv");

        printMetrics(model1);
        printMetrics(model2);
        printMetrics(model3);

        Metrics bestBCE = model1;
        if (model2.bce < bestBCE.bce) bestBCE = model2;
        if (model3.bce < bestBCE.bce) bestBCE = model3;

        Metrics bestAccuracy = model1;
        if (model2.accuracy > bestAccuracy.accuracy) bestAccuracy = model2;
        if (model3.accuracy > bestAccuracy.accuracy) bestAccuracy = model3;

        Metrics bestPrecision = model1;
        if (model2.precision > bestPrecision.precision) bestPrecision = model2;
        if (model3.precision > bestPrecision.precision) bestPrecision = model3;

        Metrics bestRecall = model1;
        if (model2.recall > bestRecall.recall) bestRecall = model2;
        if (model3.recall > bestRecall.recall) bestRecall = model3;

        Metrics bestF1 = model1;
        if (model2.f1Score > bestF1.f1Score) bestF1 = model2;
        if (model3.f1Score > bestF1.f1Score) bestF1 = model3;

        Metrics bestAucRoc = model1;
        if (model2.aucRoc > bestAucRoc.aucRoc) bestAucRoc = model2;
        if (model3.aucRoc > bestAucRoc.aucRoc) bestAucRoc = model3;

        System.out.println("According to BCE, The best model is " + bestBCE.fileName);
        System.out.println("According to Accuracy, The best model is " + bestAccuracy.fileName);
        System.out.println("According to Precision, The best model is " + bestPrecision.fileName);
        System.out.println("According to Recall, The best model is " + bestRecall.fileName);
        System.out.println("According to F1 score, The best model is " + bestF1.fileName);
        System.out.println("According to AUC ROC, The best model is " + bestAucRoc.fileName);
    }

    public static Metrics evaluateModel(String filePath) {
        try {
            FileReader fileReader = new FileReader(filePath);
            CSVReader csvReader = new CSVReaderBuilder(fileReader).withSkipLines(1).build();
            List<String[]> allData = csvReader.readAll();
            csvReader.close();

            double epsilon = 0.000001;
            double sumBCE = 0.0;

            int tp = 0;
            int fp = 0;
            int fn = 0;
            int tn = 0;

            List<PredictionPoint> points = new ArrayList<PredictionPoint>();

            for (String[] row : allData) {
                int yTrue = Integer.parseInt(row[0]);
                double yPredicted = Double.parseDouble(row[1]);

                if (yPredicted < epsilon) {
                    yPredicted = epsilon;
                }
                if (yPredicted > 1.0 - epsilon) {
                    yPredicted = 1.0 - epsilon;
                }

                sumBCE += -(yTrue * Math.log(yPredicted) + (1 - yTrue) * Math.log(1 - yPredicted));

                int yHat;
                if (yPredicted >= 0.5) {
                    yHat = 1;
                } else {
                    yHat = 0;
                }

                if (yHat == 1 && yTrue == 1) {
                    tp++;
                } else if (yHat == 1 && yTrue == 0) {
                    fp++;
                } else if (yHat == 0 && yTrue == 1) {
                    fn++;
                } else {
                    tn++;
                }

                points.add(new PredictionPoint(yTrue, yPredicted));
            }

            int total = tp + fp + fn + tn;

            double bce = sumBCE / total;
            double accuracy = (double) (tp + tn) / total;
            double precision = (double) tp / (tp + fp);
            double recall = (double) tp / (tp + fn);
            double f1Score = (2.0 * precision * recall) / (precision + recall);
            double aucRoc = calculateAucRoc(points);

            return new Metrics(filePath, bce, tp, fp, fn, tn, accuracy, precision, recall, f1Score, aucRoc);

        } catch (Exception e) {
            System.out.println("Error reading the CSV file: " + filePath);
            return null;
        }
    }

    public static double calculateAucRoc(List<PredictionPoint> points) {
        Collections.sort(points, new Comparator<PredictionPoint>() {
            public int compare(PredictionPoint a, PredictionPoint b) {
                return Double.compare(b.yPredicted, a.yPredicted);
            }
        });

        int positives = 0;
        int negatives = 0;

        for (PredictionPoint point : points) {
            if (point.yTrue == 1) {
                positives++;
            } else {
                negatives++;
            }
        }

        double previousTPR = 0.0;
        double previousFPR = 0.0;
        double auc = 0.0;

        int tpCount = 0;
        int fpCount = 0;

        for (PredictionPoint point : points) {
            if (point.yTrue == 1) {
                tpCount++;
            } else {
                fpCount++;
            }

            double tpr = (double) tpCount / positives;
            double fpr = (double) fpCount / negatives;

            auc += (fpr - previousFPR) * (tpr + previousTPR) / 2.0;

            previousTPR = tpr;
            previousFPR = fpr;
        }

        return auc;
    }

    public static void printMetrics(Metrics model) {
        System.out.println("for " + model.fileName);
        System.out.println("\tBCE =" + model.bce);
        System.out.println("\tConfusion matrix");
        System.out.println("\t\t\ty=1\t\ty=0");
        System.out.println("\t\ty^=1\t" + model.tp + "\t" + model.fp);
        System.out.println("\t\ty^=0\t" + model.fn + "\t" + model.tn);
        System.out.println("\tAccuracy =" + model.accuracy);
        System.out.println("\tPrecision =" + model.precision);
        System.out.println("\tRecall =" + model.recall);
        System.out.println("\tf1 score =" + model.f1Score);
        System.out.println("\tauc roc =" + model.aucRoc);
    }
}
