package com.healthapp.bodynex.models;

public class Dashboard {
    private String greetingName;
    private int healthScore;
    private String healthScoreStatus;

    private Double bmiValue;
    private String bmiCategory;

    private int steps;
    private Double distanceKm;

    private Integer sleepMinutes;
    private Integer sleepScore;
    private String sleepQuality;

    private Integer bloodPressureSystolic;
    private Integer bloodPressureDiastolic;
    private String bloodPressureStatus;

    private Double waterIntakeL;
    private Double waterGoalL;
    private Double caloriesBurned;
    private Double caloriesGoal;

    private Integer mealsCount;
    private Integer mealsGoal;
    private Integer workoutMinutes;
    private Integer workoutGoalMinutes;
    private String mood;

    public String getGreetingName() { return greetingName; }
    public int getHealthScore() { return healthScore; }
    public String getHealthScoreStatus() { return healthScoreStatus; }
    public Double getBmiValue() { return bmiValue; }
    public String getBmiCategory() { return bmiCategory; }
    public int getSteps() { return steps; }
    public Double getDistanceKm() { return distanceKm; }
    public Integer getSleepMinutes() { return sleepMinutes; }
    public Integer getSleepScore() { return sleepScore; }
    public String getSleepQuality() { return sleepQuality; }
    public Integer getBloodPressureSystolic() { return bloodPressureSystolic; }
    public Integer getBloodPressureDiastolic() { return bloodPressureDiastolic; }
    public String getBloodPressureStatus() { return bloodPressureStatus; }
    public Double getWaterIntakeL() { return waterIntakeL; }
    public Double getWaterGoalL() { return waterGoalL; }
    public Double getCaloriesBurned() { return caloriesBurned; }
    public Double getCaloriesGoal() { return caloriesGoal; }
    public Integer getMealsCount() { return mealsCount; }
    public Integer getMealsGoal() { return mealsGoal; }
    public Integer getWorkoutMinutes() { return workoutMinutes; }
    public Integer getWorkoutGoalMinutes() { return workoutGoalMinutes; }
    public String getMood() { return mood; }
}
