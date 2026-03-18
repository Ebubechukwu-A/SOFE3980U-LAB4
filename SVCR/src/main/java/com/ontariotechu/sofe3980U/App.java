package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.List;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

public class App {

    static class Metrics {
        String fileName;
        double mse;
        double mae;
        double mare;

        Metrics(String fileName, double mse, double mae, double mare) {
            this.fileName = fileName;
            this.mse = mse;
            this.mae = mae;
            this.mare = mare;
        }
    }

    public static void main(String[] args) {
        Metrics model1 = evaluateModel("model_1.csv");
        Metrics model2 = evaluateModel("model_2.csv");
        Metrics model3 = evaluateModel("model_3.csv");

        printMetrics(model1);
        printMetrics(model2);
        printMetrics(model3);

        Metrics bestMSE = model1;
        if (model2.mse < bestMSE.mse) {
            bestMSE = model2;
        }
        if (model3.mse < bestMSE.mse) {
            bestMSE = model3;
        }

        Metrics bestMAE = model1;
        if (model2.mae < bestMAE.mae) {
            bestMAE = model2;
        }
        if (model3.mae < bestMAE.mae) {
            bestMAE = model3;
        }

        Metrics bestMARE = model1;
        if (model2.mare < bestMARE.mare) {
            bestMARE = model2;
        }
        if (model3.mare < bestMARE.mare) {
            bestMARE = model3;
        }

        System.out.println("According to MSE, The best model is " + bestMSE.fileName);
        System.out.println("According to MAE, The best model is " + bestMAE.fileName);
        System.out.println("According to MARE, The best model is " + bestMARE.fileName);
    }

    public static Metrics evaluateModel(String filePath) {
        try {
            FileReader fileReader = new FileReader(filePath);
            CSVReader csvReader = new CSVReaderBuilder(fileReader).withSkipLines(1).build();
            List<String[]> allData = csvReader.readAll();
            csvReader.close();

            double sumSquaredError = 0;
            double sumAbsoluteError = 0;
            double sumRelativeError = 0;
            double epsilon = 0.000001;
            int count = 0;

            for (String[] row : allData) {
                double y_true = Double.parseDouble(row[0]);
                double y_predicted = Double.parseDouble(row[1]);

                double error = y_true - y_predicted;

                sumSquaredError += error * error;
                sumAbsoluteError += Math.abs(error);
                sumRelativeError += Math.abs(error) / (Math.abs(y_true) + epsilon);

                count++;
            }

            double mse = sumSquaredError / count;
            double mae = sumAbsoluteError / count;
            double mare = sumRelativeError / count;

            return new Metrics(filePath, mse, mae, mare);

        } catch (Exception e) {
            System.out.println("Error reading the CSV file: " + filePath);
            return null;
        }
    }

    public static void printMetrics(Metrics model) {
        System.out.println("for " + model.fileName);
        System.out.println("\tMSE =" + model.mse);
        System.out.println("\tMAE =" + model.mae);
        System.out.println("\tMARE =" + model.mare);
    }
}
