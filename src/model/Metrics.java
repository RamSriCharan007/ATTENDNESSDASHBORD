// src/model/Metrics.java
package model;

public class Metrics {
    private double attendancePct;
    private int totalMarks;
    private boolean atRisk;

    public Metrics(double attendancePct, int totalMarks) {
        this.attendancePct = attendancePct;
        this.totalMarks = totalMarks;
    }

    public double getAttendancePct() { return attendancePct; }
    public int getTotalMarks() { return totalMarks; }
    public boolean isAtRisk() { return atRisk; }
    public void setAtRisk(boolean atRisk) { this.atRisk = atRisk; }
}
