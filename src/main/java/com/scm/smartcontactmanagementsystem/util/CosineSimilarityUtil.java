package com.scm.smartcontactmanagementsystem.util;

import com.scm.smartcontactmanagementsystem.model.Contact;

public class CosineSimilarityUtil {
    public static double similarity(double[] vectorA, double[] vectorB) {
        double dot = 0.0, normA = 0.0, normB = 0.0;
        for (int i = 0; i < vectorA.length; i++) {
            dot += vectorA[i] * vectorB[i];
            normA += Math.pow(vectorA[i], 2);
            normB += Math.pow(vectorB[i], 2);
        }
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    public static double encodeServiceType(String serviceType) {
        switch (serviceType.toLowerCase()) {
            case "plumber": return 1.0;
            case "electrician": return 2.0;
            case "tutor": return 3.0;
            default: return 0.0;
        }
    }

    public static double normalizeLat(double lat) { return (lat + 90) / 180.0; }
    public static double normalizeLon(double lon) { return (lon + 180) / 360.0; }
    public static double normalizeRating(double rating) { return rating / 5.0; }

    public static double[] getFeatureVector(Contact c) {
        double service = encodeServiceType(c.getServiceType());
        double lat = normalizeLat(c.getAddress().getLatitude());
        double lon = normalizeLon(c.getAddress().getLongitude());
        double rating = normalizeRating(
                c.getReviews().stream().mapToDouble(r -> r.getRating()).average().orElse(0)
        );
        return new double[]{service, lat, lon, rating};
    }
}
