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
		String[] files = {"model_1.csv", "model_2.csv", "model_3.csv"};
		Map<String, Metrics> results = new HashMap<>();

		for (String file : files) {
			Metrics m = evaluate(file);
			results.put(file, m);

			System.out.println("for " + file);
			System.out.println("\tBCE =" + m.bce);

			System.out.println("\tConfusion matrix");
			System.out.println("\t\t\ty=1\t\ty=0");
			System.out.println("\t\ty^=1\t" + m.tp + "\t" + m.fp);
			System.out.println("\t\ty^=0\t" + m.fn + "\t" + m.tn);

			System.out.println("\tAccuracy =" + m.accuracy);
			System.out.println("\tPrecision =" + m.precision);
			System.out.println("\tRecall =" + m.recall);
			System.out.println("\tf1 score =" + m.f1);
			System.out.println("\tauc roc =" + m.auc);
		}

		printBest(results);
	}

	static class Metrics {
		float bce, accuracy, precision, recall, f1, auc;
		int tp, fp, fn, tn;
	}

	public static Metrics evaluate(String filePath) {
		List<String[]> allData;

		try {
			InputStream is = App.class.getClassLoader().getResourceAsStream(filePath);
			CSVReader reader = new CSVReader(new InputStreamReader(is));
			allData = reader.readAll();
		} catch (Exception e) {
			System.out.println("Error reading " + filePath);
			return new Metrics();
		}

		Metrics m = new Metrics();

		float bceSum = 0;
		int n = 0;

		List<Float> yTrueList = new ArrayList<>();
		List<Float> yPredList = new ArrayList<>();

		for (String[] row : allData) {
			try {
				int y_true = Integer.parseInt(row[0]);
				float y_pred = Float.parseFloat(row[1]);

				// clamp predictions (avoid log(0))
				y_pred = Math.max(1e-7f, Math.min(1 - 1e-7f, y_pred));

				// BCE
				bceSum += -(y_true * Math.log(y_pred) + (1 - y_true) * Math.log(1 - y_pred));

				// threshold = 0.5
				int y_hat = (y_pred >= 0.5) ? 1 : 0;

				if (y_true == 1 && y_hat == 1) m.tp++;
				else if (y_true == 0 && y_hat == 1) m.fp++;
				else if (y_true == 1 && y_hat == 0) m.fn++;
				else if (y_true == 0 && y_hat == 0) m.tn++;

				yTrueList.add((float) y_true);
				yPredList.add(y_pred);

				n++;
			} catch (Exception e) {
				// skip header or bad rows
			}
		}

		// Metrics
		m.bce = bceSum / n;
		m.accuracy = (float)(m.tp + m.tn) / n;
		m.precision = (float)m.tp / (m.tp + m.fp);
		m.recall = (float)m.tp / (m.tp + m.fn);
		m.f1 = 2 * (m.precision * m.recall) / (m.precision + m.recall);

		m.auc = computeAUC(yTrueList, yPredList);

		return m;
	}

	// AUC using ranking method
	public static float computeAUC(List<Float> yTrue, List<Float> yPred) {
		int n = yTrue.size();

		List<int[]> paired = new ArrayList<>();
		for (int i = 0; i < n; i++) {
			paired.add(new int[]{i, i});
		}

		// sort by prediction
		paired.sort((a, b) -> Float.compare(yPred.get(a[0]), yPred.get(b[0])));

		int rank = 1;
		float sumRanksPos = 0;
		int pos = 0, neg = 0;

		for (int[] p : paired) {
			int i = p[0];
			if (yTrue.get(i) == 1) {
				sumRanksPos += rank;
				pos++;
			} else {
				neg++;
			}
			rank++;
		}

		if (pos == 0 || neg == 0) return 0;

		return (sumRanksPos - pos * (pos + 1) / 2.0f) / (pos * neg);
	}

	public static void printBest(Map<String, Metrics> results) {
		String bestBCE = "", bestAcc = "", bestPrec = "", bestRec = "", bestF1 = "", bestAUC = "";

		float minBCE = Float.MAX_VALUE;
		float maxAcc = 0, maxPrec = 0, maxRec = 0, maxF1 = 0, maxAUC = 0;

		for (String file : results.keySet()) {
			Metrics m = results.get(file);

			if (m.bce < minBCE) { minBCE = m.bce; bestBCE = file; }
			if (m.accuracy > maxAcc) { maxAcc = m.accuracy; bestAcc = file; }
			if (m.precision > maxPrec) { maxPrec = m.precision; bestPrec = file; }
			if (m.recall > maxRec) { maxRec = m.recall; bestRec = file; }
			if (m.f1 > maxF1) { maxF1 = m.f1; bestF1 = file; }
			if (m.auc > maxAUC) { maxAUC = m.auc; bestAUC = file; }
		}

		System.out.println("According to BCE, The best model is " + bestBCE);
		System.out.println("According to Accuracy, The best model is " + bestAcc);
		System.out.println("According to Precision, The best model is " + bestPrec);
		System.out.println("According to Recall, The best model is " + bestRec);
		System.out.println("According to F1 score, The best model is " + bestF1);
		System.out.println("According to AUC ROC, The best model is " + bestAUC);
	}
}
