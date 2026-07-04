package com.healthapp.bodynex.models;

public class DailyTrackingResponse {
    private Long id;
    private String trackDate;
    private double waterIntakeL;
    private double waterGoalL;
    private int mealsCount;
    private int mealsGoal;
    private int workoutMinutes;
    private int workoutGoalMinutes;
    private String mood;
    private String symptoms;

    public Long getId() { return id; }
    public double getWaterIntakeL() { return waterIntakeL; }
    public double getWaterGoalL() { return waterGoalL; }
    public int getMealsCount() { return mealsCount; }
    public int getMealsGoal() { return mealsGoal; }
    public int getWorkoutMinutes() { return workoutMinutes; }
    public int getWorkoutGoalMinutes() { return workoutGoalMinutes; }
    public String getMood() { return mood; }
    public String getSymptoms() { return symptoms; }
}