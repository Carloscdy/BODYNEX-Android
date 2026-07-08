package com.healthapp.bodynex.models;

public class RiskFactor {
    private String name;
    private int score;
    private String status;
    private String recommendation;
    private boolean hasData;

    public String getName() { return name; }
    public int getScore() { return score; }
    public String getStatus() { return status; }
    public String getRecommendation() { return recommendation; }
    public boolean isHasData() { return hasData; }
}