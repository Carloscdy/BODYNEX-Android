package com.healthapp.bodynex.models;

public class GoalsRequestModel {
    private Double waterGoalL;
    private Double calorieGoal;
    private Integer stepGoal;
    private Double sleepGoalHours;

    public GoalsRequestModel(Double waterGoalL, Double calorieGoal,
                             Integer stepGoal, Double sleepGoalHours) {
        this.waterGoalL = waterGoalL;
        this.calorieGoal = calorieGoal;
        this.stepGoal = stepGoal;
        this.sleepGoalHours = sleepGoalHours;
    }
}