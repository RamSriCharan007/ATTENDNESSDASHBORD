// src/app/DashboardApp.java
package app;

import model.Student;
import model.Metrics;
import service.*;
import report.*;
import exception.DataMismatchException;

import java.util.*;
import java.util.stream.Collectors;

public class DashboardApp {

    private static Map<Student, Metrics> data = new HashMap<>();
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            System.out.println("=== Digital Attendance & Performance Dashboard ===");
            System.out.println("1. Load CSV & Process");
            System.out.println("2. Analyze & Compute Correlation");
            System.out.println("3. Generate Defaulters Report");
            System.out.println("4. View My Result (Student ID)");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            int ch = Integer.parseInt(sc.nextLine());

            try {
                switch (ch) {
                    case 1 -> loadAndJoin();
                    case 2 -> computeCorrelation();
                    case 3 -> generateDefaulters();
                    case 4 -> viewPersonalResult();
                    case 5 -> running = false;
                    default -> System.out.println("Invalid choice");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            System.out.println();
        }
    }

    private static void loadAndJoin() throws Exception {
        System.out.print("Enter attendance.csv path: ");
        String attPath = sc.nextLine().trim();
        System.out.print("Enter marks.csv path: ");
        String marksPath = sc.nextLine().trim();

        var att = CsvLoader.loadAttendance(attPath);
        var marks = CsvLoader.loadMarks(marksPath);
        data = CsvLoader.joinData(att, marks);
        System.out.println("Loaded & joined records: " + data.size());
    }

    private static void computeCorrelation() throws Exception {
        if (data.isEmpty()) {
            System.out.println("Please load data first (option 1).");
            return;
        }
        Analyzer analyzer = new CorrelationAnalyzer();
        double r = analyzer.analyze(data);
        System.out.println("Pearson correlation r = " + String.format("%.4f", r));
        CorrelationReport cr = new CorrelationReport(data, r);
        cr.generate("correlation.txt");
        System.out.println("correlation.txt generated.");
    }

    private static void generateDefaulters() throws Exception {
        if (data.isEmpty()) {
            System.out.println("Please load data first (option 1).");
            return;
        }
        RiskStrategy strategy = new DefaultRiskStrategy(75.0, 150);
        // mark atRisk in Metrics
        data.forEach((s, m) -> m.setAtRisk(strategy.isAtRisk(m)));

        DefaultersReport dr = new DefaultersReport(data, strategy);
        dr.generate("defaulters.csv");
        System.out.println("defaulters.csv generated.");
    }

    private static void viewPersonalResult() {
        if (data.isEmpty()) {
            System.out.println("Please load data first (option 1).");
            return;
        }
        System.out.print("Enter your Student ID: ");
        String id = sc.nextLine().trim();

        Optional<Map.Entry<Student, Metrics>> opt = data.entrySet()
            .stream()
            .filter(e -> e.getKey().getStudentId().equalsIgnoreCase(id))
            .findFirst();

        if (opt.isEmpty()) {
            System.out.println("No record found for ID: " + id);
            return;
        }
        Student s = opt.get().getKey();
        Metrics m = opt.get().getValue();
        System.out.println("--- YOUR RESULT ---");
        System.out.println("ID: " + s.getStudentId() + " Name: " + s.getName());
        System.out.println("Attendance: " + String.format("%.2f", m.getAttendancePct()) + "%");
        System.out.println("Total Marks: " + m.getTotalMarks());
        System.out.println("Status: " + (m.isAtRisk() ? "AT-RISK" : "OK"));
    }
}
