// src/report/AbstractReport.java
package report;

import java.util.Map;
import model.Student;
import model.Metrics;

public abstract class AbstractReport {
    protected Map<Student, Metrics> data;

    public AbstractReport(Map<Student, Metrics> data) {
        this.data = data;
    }

    public abstract void generate(String outputPath) throws Exception;
}
