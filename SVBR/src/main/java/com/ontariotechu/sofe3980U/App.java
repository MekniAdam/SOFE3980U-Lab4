package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.List;
import com.opencsv.*;

public class App
{
	static void evaluateModel(String filePath) {
		FileReader filereader;
		List<String[]> allData;
		try {
			filereader = new FileReader(filePath);
			CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
			allData = csvReader.readAll();
		} catch (Exception e) {
			System.out.println("Error reading the CSV file: " + filePath);
			return;
		}

		int n = allData.size();
		int[] yTrue   = new int[n];
		float[] yPred = new float[n];

		for (int i = 0; i < n; i++) {
			yTrue[i] = Integer.parseInt(allData.get(i)[0].trim());
			yPred[i] = Float.parseFloat(allData.get(i)[1].trim());
		}

		float epsilon = 1e-15f;
		double bceSum = 0;
		for (int i = 0; i < n; i++) {
			if (yTrue[i] == 1) bceSum += Math.log(yPred[i] + epsilon);
			else bceSum += Math.log(1 - yPred[i] + epsilon);
		}
		float bce = (float)(-bceSum / n);

		int TP = 0, FP = 0, TN = 0, FN = 0;
		for (int i = 0; i < n; i++) {
			int pred = (yPred[i] >= 0.5f) ? 1 : 0;
			if      (yTrue[i] == 1 && pred == 1) TP++;
			else if (yTrue[i] == 0 && pred == 1) FP++;
			else if (yTrue[i] == 0 && pred == 0) TN++;
			else FN++;
		}

		float accuracy  = (float)(TP + TN) / n;
		float precision = (float) TP / (TP + FP);
		float recall    = (float) TP / (TP + FN);
		float f1        = 2 * precision * recall / (precision + recall);

		int nPositive = 0, nNegative = 0;
		for (int i = 0; i < n; i++) {
			if (yTrue[i] == 1) nPositive++; else nNegative++;
		}

		double[] xRoc = new double[101];
		double[] yRoc = new double[101];
		for (int t = 0; t <= 100; t++) {
			float th = t / 100.0f;
			int tp = 0, fp = 0;
			for (int i = 0; i < n; i++) {
				if (yTrue[i] == 1 && yPred[i] >= th) tp++;
				if (yTrue[i] == 0 && yPred[i] >= th) fp++;
			}
			yRoc[t] = (double) tp / nPositive;
			xRoc[t] = (double) fp / nNegative;
		}

		double auc = 0;
		for (int i = 1; i <= 100; i++) {
			auc += (yRoc[i-1] + yRoc[i]) * Math.abs(xRoc[i-1] - xRoc[i]) / 2.0;
		}

		System.out.println("for " + filePath);
		System.out.println("\tBCE =" + bce);
		System.out.println("\tConfusion matrix");
		System.out.println("\t\t\ty=1\t y=0");
		System.out.println("\t\ty^=1\t" + TP + "\t" + FP);
		System.out.println("\t\ty^=0\t" + FN + "\t" + TN);
		System.out.println("\tAccuracy ="  + accuracy);
		System.out.println("\tPrecision =" + precision);
		System.out.println("\tRecall ="    + recall);
		System.out.println("\tf1 score ="  + f1);
		System.out.println("\tauc roc ="   + (float) auc);
	}

	public static void main(String[] args)
	{
		String[] models = {"model_1.csv", "model_2.csv", "model_3.csv"};
		float[] bces       = new float[3];
		float[] accuracies = new float[3];
		float[] precisions = new float[3];
		float[] recalls    = new float[3];
		float[] f1s        = new float[3];
		float[] aucs       = new float[3];

		for (int idx = 0; idx < models.length; idx++) {
			FileReader filereader;
			List<String[]> allData;
			try {
				filereader = new FileReader(models[idx]);
				CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
				allData = csvReader.readAll();
			} catch (Exception e) { return; }

			int n = allData.size();
			int[] yTrue   = new int[n];
			float[] yPred = new float[n];
			for (int i = 0; i < n; i++) {
				yTrue[i] = Integer.parseInt(allData.get(i)[0].trim());
				yPred[i] = Float.parseFloat(allData.get(i)[1].trim());
			}

			float epsilon = 1e-15f;
			double bceSum = 0;
			for (int i = 0; i < n; i++) {
				if (yTrue[i] == 1) bceSum += Math.log(yPred[i] + epsilon);
				else bceSum += Math.log(1 - yPred[i] + epsilon);
			}
			bces[idx] = (float)(-bceSum / n);

			int TP = 0, FP = 0, TN = 0, FN = 0;
			for (int i = 0; i < n; i++) {
				int pred = (yPred[i] >= 0.5f) ? 1 : 0;
				if      (yTrue[i] == 1 && pred == 1) TP++;
				else if (yTrue[i] == 0 && pred == 1) FP++;
				else if (yTrue[i] == 0 && pred == 0) TN++;
				else FN++;
			}
			accuracies[idx] = (float)(TP + TN) / n;
			precisions[idx] = (float) TP / (TP + FP);
			recalls[idx]    = (float) TP / (TP + FN);
			f1s[idx]        = 2 * precisions[idx] * recalls[idx] / (precisions[idx] + recalls[idx]);

			int nPos = 0, nNeg = 0;
			for (int i = 0; i < n; i++) { if (yTrue[i] == 1) nPos++; else nNeg++; }
			double[] xR = new double[101], yR = new double[101];
			for (int t = 0; t <= 100; t++) {
				float th = t / 100.0f; int tp = 0, fp = 0;
				for (int i = 0; i < n; i++) {
					if (yTrue[i] == 1 && yPred[i] >= th) tp++;
					if (yTrue[i] == 0 && yPred[i] >= th) fp++;
				}
				yR[t] = (double) tp / nPos; xR[t] = (double) fp / nNeg;
			}
			double auc = 0;
			for (int i = 1; i <= 100; i++) auc += (yR[i-1]+yR[i]) * Math.abs(xR[i-1]-xR[i]) / 2.0;
			aucs[idx] = (float) auc;
		}

		for (String model : models) evaluateModel(model);

		int bestBCE = 0, bestAcc = 0, bestPrec = 0, bestRec = 0, bestF1 = 0, bestAUC = 0;
		for (int i = 1; i < 3; i++) {
			if (bces[i]       < bces[bestBCE])       bestBCE  = i;
			if (accuracies[i] > accuracies[bestAcc])  bestAcc  = i;
			if (precisions[i] > precisions[bestPrec]) bestPrec = i;
			if (recalls[i]    > recalls[bestRec])     bestRec  = i;
			if (f1s[i]        > f1s[bestF1])          bestF1   = i;
			if (aucs[i]       > aucs[bestAUC])        bestAUC  = i;
		}

		System.out.println("According to BCE, The best model is "      + models[bestBCE]);
		System.out.println("According to Accuracy, The best model is " + models[bestAcc]);
		System.out.println("According to Precision, The best model is "+ models[bestPrec]);
		System.out.println("According to Recall, The best model is "   + models[bestRec]);
		System.out.println("According to F1 score, The best model is " + models[bestF1]);
		System.out.println("According to AUC ROC, The best model is "  + models[bestAUC]);
	}
}