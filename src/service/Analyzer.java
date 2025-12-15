// src/service/Analyzer.java
package service;

import java.util.Map;
import model.Student;
import model.Metrics;

public interface Analyzer {
    double analyze(Map<Student, Metrics> data) throws Exception;
}
