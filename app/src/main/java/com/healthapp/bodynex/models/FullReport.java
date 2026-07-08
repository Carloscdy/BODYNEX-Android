package com.healthapp.bodynex.models;

import java.util.List;

public class FullReport {
    private String fullName;
    private String generatedAt;
    private int riskScore;
    private String riskLevel;
    private String headline;
    private String summary;
    private Integer age;
    private String gender;
    private Double bmiValue;
    private String bmiCategory;
    private String bloodPressure;
    private String bloodPressureStatus;
    private String bloodSugar;
    private String bloodSugarStatus;
    private Integer sleepMinutes;
    private String sleepQuality;
    private List<RiskFactor> factors;
    private List<String> recommendations;

    public String getFullName() { return fullName; }
    public String getGeneratedAt() { return generatedAt; }
    public int getRiskScore() { return riskScore; }
    public String getRiskLevel() { return riskLevel; }
    public String getHeadline() { return headline; }
    public String getSummary() { return summary; }
    public Integer getAge() { return age; }
    public String getGender() { return gender; }
    public Double getBmiValue() { return bmiValue; }
    public String getBmiCategory() { return bmiCategory; }
    public String getBloodPressure() { return bloodPressure; }
    public String getBloodPressureStatus() { return bloodPressureStatus; }
    public String getBloodSugar() { return bloodSugar; }
    public String getBloodSugarStatus() { return bloodSugarStatus; }
    public Integer getSleepMinutes() { return sleepMinutes; }
    public String getSleepQuality() { return sleepQuality; }
    public List<RiskFactor> getFactors() { return factors; }
    public List<String> getRecommendations() { return recommendations; }
}
