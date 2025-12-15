// src/service/DefaultRiskStrategy.java
package service;

import model.Metrics;

public class DefaultRiskStrategy implements RiskStrategy {
    private double attThreshold;
    private int marksThreshold;

    public DefaultRiskStrategy(double attThreshold, int marksThreshold) {
        this.attThreshold = attThreshold;
        this.marksThreshold = marksThreshold;
    }

    @Override
    public boolean isAtRisk(Metrics m) {
        return m.getAttendancePct() < attThreshold || m.getTotalMarks() < marksThreshold;
    }
}
