// src/report/CorrelationReport.java
package report;

import java.io.*;
import java.util.Map;
import model.Student;
import model.Metrics;

public class CorrelationReport extends AbstractReport {

    private double r;

    public CorrelationReport(Map<Student, Metrics> data, double r) {
        super(data);
        this.r = r;
    }

    @Override
    public void generate(String outputPath) throws Exception {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(outputPath))) {
            bw.write("Correlation Coefficient: " + String.format("%.4f", r) + "\n");
            bw.write("Sample Size: " + data.size() + " students\n");
            String strength;
            double ar = Math.abs(r);
            if (ar > 0.7) strength = "STRONG";
            else if (ar > 0.3) strength = "MODERATE";
            else strength = "WEAK";
            bw.write("Interpretation: " + strength + " positive correlation\n");
        }
    }
}
