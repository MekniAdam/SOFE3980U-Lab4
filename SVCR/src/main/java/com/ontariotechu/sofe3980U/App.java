package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.List;
import com.opencsv.*;

public class App
{
	static float[] evaluateModel(String filePath) {
		FileReader filereader;
		List<String[]> allData;
		try {
			filereader = new FileReader(filePath);
			CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
			allData = csvReader.readAll();
		} catch (Exception e) {
			System.out.println("Error reading the CSV file: " + filePath);
			return null;
		}

		double msSum = 0, maSum = 0, mareSum = 0;
		float epsilon = 1e-10f;
		int n = allData.size();

		for (String[] row : allData) {
			float y_true      = Float.parseFloat(row[0]);
			float y_predicted = Float.parseFloat(row[1]);
			double diff = y_true - y_predicted;
			msSum   += diff * diff;
			maSum   += Math.abs(diff);
			mareSum += Math.abs(diff) / (Math.abs(y_true) + epsilon);
		}

		float mse  = (float)(msSum  / n);
		float mae  = (float)(maSum  / n);
		float mare = (float)(mareSum / n);
		return new float[]{mse, mae, mare};
	}

	public static void main(String[] args)
	{
		String[] models = {"model_1.csv", "model_2.csv", "model_3.csv"};
		float[][] results = new float[3][];

		for (int i = 0; i < models.length; i++) {
			results[i] = evaluateModel(models[i]);
			if (results[i] == null) return;
			System.out.println("for " + models[i]);
			System.out.println("\tMSE ="  + results[i][0]);
			System.out.println("\tMAE ="  + results[i][1]);
			System.out.println("\tMARE =" + results[i][2]);
		}

		int bestMSE = 0, bestMAE = 0, bestMARE = 0;
		for (int i = 1; i < 3; i++) {
			if (results[i][0] < results[bestMSE][0])  bestMSE  = i;
			if (results[i][1] < results[bestMAE][1])  bestMAE  = i;
			if (results[i][2] < results[bestMARE][2]) bestMARE = i;
		}

		System.out.println("According to MSE, The best model is "  + models[bestMSE]);
		System.out.println("According to MAE, The best model is "  + models[bestMAE]);
		System.out.println("According to MARE, The best model is " + models[bestMARE]);
	}
}