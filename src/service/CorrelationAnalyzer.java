// src/service/CorrelationAnalyzer.java
package service;

import java.util.*;
import model.Student;
import model.Metrics;

public class CorrelationAnalyzer implements Analyzer {

    @Override
    public double analyze(Map<Student, Metrics> data) {
        List<Double> xs = new ArrayList<>();
        List<Double> ys = new ArrayList<>();

        for (Map.Entry<Student, Metrics> e : data.entrySet()) {
            Metrics m = e.getValue();
            xs.add(m.getAttendancePct());
            ys.add((double) m.getTotalMarks());
        }

        int n = xs.size();
        if (n == 0) return 0.0;

        double meanX = xs.stream().mapToDouble(d -> d).average().orElse(0.0);
        double meanY = ys.stream().mapToDouble(d -> d).average().orElse(0.0);

        double num = 0.0, sumSqX = 0.0, sumSqY = 0.0;
        for (int i = 0; i < n; i++) {
            double dx = xs.get(i) - meanX;
            double dy = ys.get(i) - meanY;
            num += dx * dy;
            sumSqX += dx * dx;
            sumSqY += dy * dy;
        }
        if (sumSqX == 0 || sumSqY == 0) return 0.0;
        return num / Math.sqrt(sumSqX * sumSqY);
    }
}
