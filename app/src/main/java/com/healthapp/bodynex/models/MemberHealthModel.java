package com.healthapp.bodynex.models;

import java.util.List;

public class MemberHealthModel {
    private String fullName;
    private String profileImage;
    private Integer age;
    private String gender;
    private String bloodGroup;
    private Integer healthScore;
    private String healthStatus;
    private Double bmiValue;
    private String bmiCategory;
    private Double weightKg;
    private Double heightCm;
    private Double waterIntakeL;
    private Double waterGoalL;
    private Integer sleepMinutes;
    private String sleepQuality;
    private Integer bloodPressureSystolic;
    private Integer bloodPressureDiastolic;
    private String bloodPressureStatus;
    private List<Double> weightHistory;
    private List<Double> bmiHistory;

    public String getFullName() { return fullName; }
    public String getProfileImage() { return profileImage; }
    public Integer getAge() { return age; }
    public String getGender() { return gender; }
    public String getBloodGroup() { return bloodGroup; }
    public Integer getHealthScore() { return healthScore; }
    public String getHealthStatus() { return healthStatus; }
    public Double getBmiValue() { return bmiValue; }
    public String getBmiCategory() { return bmiCategory; }
    public Double getWeightKg() { return weightKg; }
    public Double getHeightCm() { return heightCm; }
    public Double getWaterIntakeL() { return waterIntakeL; }
    public Double getWaterGoalL() { return waterGoalL; }
    public Integer getSleepMinutes() { return sleepMinutes; }
    public String getSleepQuality() { return sleepQuality; }
    public Integer getBloodPressureSystolic() { return bloodPressureSystolic; }
    public Integer getBloodPressureDiastolic() { return bloodPressureDiastolic; }
    public String getBloodPressureStatus() { return bloodPressureStatus; }
    public List<Double> getWeightHistory() { return weightHistory; }
    public List<Double> getBmiHistory() { return bmiHistory; }
}