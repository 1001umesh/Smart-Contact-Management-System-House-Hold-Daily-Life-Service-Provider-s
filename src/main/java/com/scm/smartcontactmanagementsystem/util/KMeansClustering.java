package com.scm.smartcontactmanagementsystem.util;

import java.util.*;

public class KMeansClustering {

    private int k;
    private List<double[]> centroids;

    public KMeansClustering(int k) {
        this.k = k;
        this.centroids = new ArrayList<>();
    }

    public void fit(List<double[]> vectors) {
        Random rand = new Random();
        centroids = new ArrayList<>(vectors.subList(0, k));

        for (int iter = 0; iter < 10; iter++) {
            List<List<double[]>> clusters = new ArrayList<>();
            for (int i = 0; i < k; i++) clusters.add(new ArrayList<>());

            for (double[] vec : vectors) {
                int closest = getClosestCentroid(vec);
                clusters.get(closest).add(vec);
            }

            for (int i = 0; i < k; i++) {
                centroids.set(i, computeMean(clusters.get(i)));
            }
        }
    }

    public int predict(double[] vector) {
        return getClosestCentroid(vector);
    }

    private int getClosestCentroid(double[] vector) {
        double minDist = Double.MAX_VALUE;
        int closest = 0;
        for (int i = 0; i < centroids.size(); i++) {
            double dist = euclideanDistance(vector, centroids.get(i));
            if (dist < minDist) {
                minDist = dist;
                closest = i;
            }
        }
        return closest;
    }

    private double euclideanDistance(double[] a, double[] b) {
        double sum = 0;
        for (int i = 0; i < a.length; i++) sum += Math.pow(a[i] - b[i], 2);
        return Math.sqrt(sum);
    }

    private double[] computeMean(List<double[]> cluster) {
        int dim = cluster.get(0).length;
        double[] mean = new double[dim];
        for (double[] vec : cluster) {
            for (int i = 0; i < dim; i++) mean[i] += vec[i];
        }
        for (int i = 0; i < dim; i++) mean[i] /= cluster.size();
        return mean;
    }
}
