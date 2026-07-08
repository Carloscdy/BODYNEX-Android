package com.healthapp.bodynex.models;

import java.util.List;

public class RiskPredictionResponse {
    private int riskScore;
    private String riskLevel;
    private String headline;
    private String summary;
    private List<RiskFactor> factors;
    private List<String> recommendations;

    public int getRiskScore() { return riskScore; }
    public String getRiskLevel() { return riskLevel; }
    public String getHeadline() { return headline; }
    public String getSummary() { return summary; }
    public List<RiskFactor> getFactors() { return factors; }
    public List<String> getRecommendations() { return recommendations; }
}
