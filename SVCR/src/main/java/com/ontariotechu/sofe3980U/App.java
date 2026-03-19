package com.ontariotechu.sofe3980U;


import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import com.opencsv.*;

/**
 * Evaluate Single Variable Continuous Regression
 *
 */
import com.opencsv.CSVReader;
import java.io.*;
import java.util.*;

public class App {

	public static void main(String[] args) {
		String[] files = {"model_1.csv", "model_2.csv", "model_3.csv"};

		Map<String, float[]> results = new HashMap<>();

		for (String file : files) {
			float[] metrics = evaluateModel(file);
			results.put(file, metrics);

			System.out.println("for " + file);
			System.out.println("\tMSE =" + metrics[0]);
			System.out.println("\tMAE =" + metrics[1]);
			System.out.println("\tMARE =" + metrics[2]);
		}

		// Find best models
		printBest(results);
	}

	public static float[] evaluateModel(String filePath) {
		List<String[]> allData;

		try {
			InputStream is = App.class.getClassLoader().getResourceAsStream(filePath);
			CSVReader csvReader = new CSVReader(new InputStreamReader(is));
			allData = csvReader.readAll();
		} catch (Exception e) {
			System.out.println("Error reading " + filePath);
			return new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
		}

		float sumSquaredError = 0;
		float sumAbsoluteError = 0;
		float sumRelativeError = 0;
		int n = 0;

		for (String[] row : allData) {
			try {
				float y_true = Float.parseFloat(row[0]);
				float y_pred = Float.parseFloat(row[1]);

				float error = y_true - y_pred;

				sumSquaredError += error * error;
				sumAbsoluteError += Math.abs(error);

				if (y_true != 0) { // avoid divide by zero
					sumRelativeError += Math.abs(error / y_true);
				}

				n++;
			} catch (Exception e) {
				// skip bad rows (like headers)
			}
		}

		float mse = sumSquaredError / n;
		float mae = sumAbsoluteError / n;
		float mare = sumRelativeError / n;

		return new float[]{mse, mae, mare};
	}

	public static void printBest(Map<String, float[]> results) {
		String bestMSE = "", bestMAE = "", bestMARE = "";
		float minMSE = Float.MAX_VALUE;
		float minMAE = Float.MAX_VALUE;
		float minMARE = Float.MAX_VALUE;

		for (String file : results.keySet()) {
			float[] m = results.get(file);

			if (m[0] < minMSE) {
				minMSE = m[0];
				bestMSE = file;
			}
			if (m[1] < minMAE) {
				minMAE = m[1];
				bestMAE = file;
			}
			if (m[2] < minMARE) {
				minMARE = m[2];
				bestMARE = file;
			}
		}

		System.out.println("According to MSE, The best model is " + bestMSE);
		System.out.println("According to MAE, The best model is " + bestMAE);
		System.out.println("According to MARE, The best model is " + bestMARE);
	}
}