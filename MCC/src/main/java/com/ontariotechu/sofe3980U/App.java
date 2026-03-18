package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.List;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

public class App
{
    public static void main(String[] args)
    {
        String filePath = "model.csv";
        FileReader fileReader;
        List<String[]> allData;

        try {
            fileReader = new FileReader(filePath);
            CSVReader csvReader = new CSVReaderBuilder(fileReader).withSkipLines(1).build();
            allData = csvReader.readAll();
            csvReader.close();
        }
        catch (Exception e) {
            System.out.println("Error reading the CSV file");
            return;
        }

        double epsilon = 0.000001;
        double sumCE = 0.0;
        int[][] confusionMatrix = new int[5][5];

        for (String[] row : allData) {
            int yTrue = Integer.parseInt(row[0]);
            double[] yPredicted = new double[5];

            for (int i = 0; i < 5; i++) {
                yPredicted[i] = Double.parseDouble(row[i + 1]);
            }

            double trueClassProbability = yPredicted[yTrue - 1];
            if (trueClassProbability < epsilon) {
                trueClassProbability = epsilon;
            }

            sumCE += -Math.log(trueClassProbability);

            int predictedClass = 1;
            double maxValue = yPredicted[0];

            for (int i = 1; i < 5; i++) {
                if (yPredicted[i] > maxValue) {
                    maxValue = yPredicted[i];
                    predictedClass = i + 1;
                }
            }

            confusionMatrix[predictedClass - 1][yTrue - 1]++;
        }

        double ce = sumCE / allData.size();

        System.out.println("CE =" + ce);
        System.out.println("Confusion matrix");
        System.out.printf("%12s%9s%9s%9s%9s%9s%n", "", "y=1", "y=2", "y=3", "y=4", "y=5");

        for (int i = 0; i < 5; i++) {
            System.out.printf("%8s", "y^=" + (i + 1));
            for (int j = 0; j < 5; j++) {
                System.out.printf("%9d", confusionMatrix[i][j]);
            }
            System.out.println();
        }
    }
}
