// src/app/DashboardApp.java - REDUCED COMPLEXITY VERSION
package app;

import model.Student;
import model.Metrics;
import service.*;
import report.*;
import java.util.*;
import java.io.File;

public class DashboardApp {

    private static Map<Student, Metrics> data = new HashMap<>();
    private static final Scanner sc = new Scanner(System.in);
    private static final double DEFAULT_ATTENDANCE_THRESHOLD = 75.0;
    private static final int DEFAULT_MARKS_THRESHOLD = 150;

    public static void main(String[] args) {
        System.out.println(" Current Directory: " + new File(".").getAbsolutePath());
        boolean running = true;
        
        while (running) {
            displayMenu();
            int choice = readInt("Enter choice: ");

            try {
                running = processChoice(choice);
            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
                // e.printStackTrace(); // Optional: remove stack trace for cleaner console
            }
        }
        
        sc.close();
        System.out.println(" Thank you for using the dashboard!");
    }

    // --- Core Menu Logic ---

    private static void displayMenu() {
        System.out.println("\n=== Digital Attendance & Performance Dashboard ===");
        System.out.println("1. Load CSV & Process");
        System.out.println("2. Analyze & Compute Correlation");
        System.out.println("3. Generate Defaulters Report");
        System.out.println("4. View My Result (Student ID)");
        System.out.println("5. Exit");
    }

    private static boolean processChoice(int ch) throws Exception {
        switch (ch) {
            case 1 -> loadAndJoin();
            case 2 -> computeCorrelation();
            case 3 -> generateDefaulters();
            case 4 -> viewPersonalResult();
            case 5 -> { return false; } // Exit
            default -> System.out.println("❌ Invalid choice (1-5 only)");
        }
        return true; // Continue running
    }

    // --- Application Methods ---

    private static void loadAndJoin() throws Exception {
        System.out.println(" Current Directory: " + new File(".").getAbsolutePath());
        String attPath = readString("Enter attendance.csv path: ");
        String marksPath = readString("Enter marks.csv path: ");

        // File check logic is kept for robustness
        if (!new File(attPath).exists()) {
            throw new Exception("❌ attendance.csv not found: " + attPath);
        }
        if (!new File(marksPath).exists()) {
            throw new Exception("❌ marks.csv not found: " + marksPath);
        }

        var att = CsvLoader.loadAttendance(attPath);
        var marks = CsvLoader.loadMarks(marksPath);
        data = CsvLoader.joinData(att, marks);
        System.out.println(" Loaded & joined records: " + data.size() + " students");
    }

    private static void computeCorrelation() throws Exception {
        if (!checkDataLoaded()) return;

        Analyzer analyzer = new CorrelationAnalyzer();
        double r = analyzer.analyze(data);
        System.out.println(" Pearson correlation r = " + String.format("%.4f", r));
        
        CorrelationReport cr = new CorrelationReport(data, r);
        cr.generate("src/correlation.txt"); 
        System.out.println(" correlation.txt generated in project root");
    }

    private static void generateDefaulters() throws Exception {
        if (!checkDataLoaded()) return;
        
        RiskStrategy strategy = new DefaultRiskStrategy(
            DEFAULT_ATTENDANCE_THRESHOLD, DEFAULT_MARKS_THRESHOLD
        );
        
        // Use a stream for functional style and cleaner marking
        long defaultersCount = data.entrySet().stream()
            .peek(e -> e.getValue().setAtRisk(strategy.isAtRisk(e.getValue())))
            .filter(e -> e.getValue().isAtRisk())
            .count();

        DefaultersReport dr = new DefaultersReport(data, strategy);
        dr.generate("defaulters.csv");
        
        // Print the absolute path for clarity
        System.out.println(" defaulters.csv generated: " + new File("defaulters.csv").getAbsolutePath());
        System.out.println(" Defaulters count: " + defaultersCount);
    }

    private static void viewPersonalResult() {
        if (!checkDataLoaded()) return;
        String id = readString("Enter your Student ID: ");

        // Stream to find the key/metrics pair
        Optional<Map.Entry<Student, Metrics>> opt = data.entrySet().stream()
            .filter(e -> e.getKey().getStudentId().equalsIgnoreCase(id))
            .findFirst();

        if (opt.isEmpty()) {
            System.out.println(" No record found for ID: " + id);
            // Limit the available IDs printout to a small number
            String availableIds = data.keySet().stream()
                .limit(5)
                .map(Student::getStudentId)
                .collect(java.util.stream.Collectors.joining(", "));
            System.out.println("Example IDs: " + availableIds + (data.size() > 5 ? "..." : ""));
            return;
        }
        
        // Print result
        Map.Entry<Student, Metrics> entry = opt.get();
        Student s = entry.getKey();
        Metrics m = entry.getValue();
        
        System.out.println("\n---  YOUR RESULT ---");
        System.out.println(" ID: " + s.getStudentId());
        System.out.println(" Name: " + s.getName());
        System.out.printf(" Attendance: %.1f%% (%d/%d)\n", 
            m.getAttendancePct(), s.getDaysPresent(), s.getTotalDays());
        System.out.println(" Total Marks: " + m.getTotalMarks());
        System.out.println(" Status: " + (m.isAtRisk() ? "🚨 AT-RISK" : "✅ OK"));
    }

    // --- Helper Methods to Reduce Boilerplate ---

    private static boolean checkDataLoaded() {
        if (data.isEmpty()) {
            System.out.println("⚠️ Please load data first (option 1).");
            return false;
        }
        return true;
    }

    private static String readString(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static int readInt(String prompt) {
        // Simple I/O helper
        while (true) {
            try {
                return Integer.parseInt(readString(prompt));
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid input. Please enter a number.");
            }
        }
    }
}