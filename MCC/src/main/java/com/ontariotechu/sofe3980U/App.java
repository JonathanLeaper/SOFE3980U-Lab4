package com.ontariotechu.sofe3980U;


import java.io.FileReader; 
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

		String filePath = "model.csv";
		List<String[]> allData;

		try {
			InputStream is = App.class.getClassLoader().getResourceAsStream(filePath);

			if (is == null) {
				System.out.println("File not found in resources!");
				return;
			}

			CSVReader csvReader = new CSVReader(new InputStreamReader(is));
			allData = csvReader.readAll();

		} catch (Exception e) {
			System.out.println("Error reading the CSV file");
			return;
		}

		float ceSum = 0;
		int n = 0;

		int[][] confusion = new int[5][5]; // [pred][true]

		for (String[] row : allData) {
			try {
				int y_true = Integer.parseInt(row[0]); // 1–5

				float[] probs = new float[5];
				for (int i = 0; i < 5; i++) {
					probs[i] = Float.parseFloat(row[i + 1]);
				}

				// clamp probabilities (avoid log(0))
				for (int i = 0; i < 5; i++) {
					probs[i] = Math.max(1e-7f, Math.min(1 - 1e-7f, probs[i]));
				}

				// Cross Entropy
				float p_true = probs[y_true - 1];
				ceSum += -Math.log(p_true);

				// Argmax prediction
				int y_hat = 0;
				float max = probs[0];
				for (int i = 1; i < 5; i++) {
					if (probs[i] > max) {
						max = probs[i];
						y_hat = i;
					}
				}

				// confusion matrix [pred][true]
				confusion[y_hat][y_true - 1]++;

				n++;

			} catch (Exception e) {
				// skip header or bad rows
			}
		}

		float ce = ceSum / n;

		// Output
		System.out.println("CE =" + ce);
		System.out.println("Confusion matrix");
		System.out.println("\t\ty=1\t\ty=2\t\ty=3\t\ty=4\t\ty=5");

		for (int i = 0; i < 5; i++) {
			System.out.print("\ty^=" + (i + 1) + "\t");
			for (int j = 0; j < 5; j++) {
				System.out.print(confusion[i][j] + "\t");
			}
			System.out.println();
		}
	}
}
