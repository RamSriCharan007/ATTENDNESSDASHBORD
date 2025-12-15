// src/model/Student.java
package model;

public class Student extends Person {
    private int totalDays;
    private int daysPresent;
    private int totalMarks;

    public Student(String studentId, String name,
                   int totalDays, int daysPresent, int totalMarks) {
        super(studentId, name);
        this.totalDays = totalDays;
        this.daysPresent = daysPresent;
        this.totalMarks = totalMarks;
    }

    public int getTotalDays() { return totalDays; }
    public int getDaysPresent() { return daysPresent; }
    public int getTotalMarks() { return totalMarks; }

    public double getAttendancePct() {
        return totalDays > 0 ? (daysPresent * 100.0 / totalDays) : 0.0;
    }
}
