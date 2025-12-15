// src/service/CsvLoader.java
package service;

import java.io.*;
import java.util.*;
import model.Student;
import model.Metrics;
import exception.DataMismatchException;

public class CsvLoader {

    public static Map<String, String[]> loadAttendance(String path) throws IOException {
        Map<String, String[]> map = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line = br.readLine(); // header
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",");
                if (p.length < 4) continue;
                map.put(p[0].trim(), p);
            }
        }
        return map;
    }

    public static Map<String, String[]> loadMarks(String path) throws IOException {
        Map<String, String[]> map = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line = br.readLine(); // header
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",");
                if (p.length < 2) continue;
                map.put(p[0].trim(), p);
            }
        }
        return map;
    }

    public static Map<Student, Metrics> joinData(
            Map<String, String[]> att,
            Map<String, String[]> marks) throws DataMismatchException {

        Map<Student, Metrics> result = new HashMap<>();

        for (String id : att.keySet()) {
            String[] a = att.get(id);
            String[] m = marks.get(id);
            if (m == null) {
                throw new DataMismatchException("Missing marks for studentId: " + id);
            }
            String name = a[1].trim();
            int totalDays = Integer.parseInt(a[2].trim());
            int daysPresent = Integer.parseInt(a[3].trim());
            int totalMarks = Integer.parseInt(m[1].trim());

            Student s = new Student(id, name, totalDays, daysPresent, totalMarks);
            Metrics metrics = new Metrics(s.getAttendancePct(), totalMarks);
            result.put(s, metrics);
        }
        return result;
    }
}
