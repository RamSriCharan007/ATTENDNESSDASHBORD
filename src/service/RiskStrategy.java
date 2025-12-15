// src/service/RiskStrategy.java
package service;

import model.Metrics;

public interface RiskStrategy {
    boolean isAtRisk(Metrics m);
}
