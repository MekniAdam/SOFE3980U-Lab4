package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.List;
import com.opencsv.*;

public class App
{
	public static void main(String[] args)
	{
		String filePath = "model.csv";
		FileReader filereader;
		List<String[]> allData;
		try {
			filereader = new FileReader(filePath);
			CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
			allData = csvReader.readAll();
		} catch (Exception e) {
			System.out.println("Error reading the CSV file");
			return;
		}

		int n = allData.size();
		int numClasses = 5;
		int[][] confusion = new int[numClasses][numClasses];
		double ceSum = 0;
		float epsilon = 1e-15f;

		for (String[] row : allData) {
			int yTrue = Integer.parseInt(row[0].trim());

			float[] probs = new float[numClasses];
			for (int j = 0; j < numClasses; j++) {
				probs[j] = Float.parseFloat(row[j + 1].trim());
			}

			ceSum += Math.log(probs[yTrue - 1] + epsilon);

			int yPred = 0;
			for (int j = 1; j < numClasses; j++) {
				if (probs[j] > probs[yPred]) yPred = j;
			}

			confusion[yPred][yTrue - 1]++;
		}

		float ce = (float)(-ceSum / n);
		System.out.println("CE =" + ce);

		System.out.println("Confusion matrix");
		System.out.print("\t\t");
		for (int j = 1; j <= numClasses; j++) {
			System.out.print("y=" + j + "\t ");
		}
		System.out.println();

		for (int i = 0; i < numClasses; i++) {
			System.out.print("\ty^=" + (i + 1) + "\t");
			for (int j = 0; j < numClasses; j++) {
				System.out.print(confusion[i][j] + "\t");
			}
			System.out.println();
		}
	}
}