// src/report/DefaultersReport.java
package report;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;
import model.Student;
import model.Metrics;
import service.RiskStrategy;

public class DefaultersReport extends AbstractReport {

    private RiskStrategy strategy;

    public DefaultersReport(Map<Student, Metrics> data, RiskStrategy strategy) {
        super(data);
        this.strategy = strategy;
    }

    @Override
    public void generate(String outputPath) throws Exception {
        List<Map.Entry<Student, Metrics>> defaulters = data.entrySet()
            .stream()
            .filter(e -> strategy.isAtRisk(e.getValue()))
            .collect(Collectors.toList());

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(outputPath))) {
            bw.write("studentId,name,attendancePct,totalMarks,riskFlag\n");
            for (Map.Entry<Student, Metrics> e : defaulters) {
                Student s = e.getKey();
                Metrics m = e.getValue();
                bw.write(s.getStudentId() + "," + s.getName() + ","
                        + String.format("%.2f", m.getAttendancePct()) + ","
                        + m.getTotalMarks() + ",AT-RISK\n");
            }
        }
    }
}
