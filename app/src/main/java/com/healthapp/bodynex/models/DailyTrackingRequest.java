package com.healthapp.bodynex.models;

public class DailyTrackingRequest {
    private final String trackDate;
    private final double waterIntakeL;
    private final int mealsCount;
    private final int workoutMinutes;
    private final String mood;       // GOOD, NEUTRAL, etc. or null
    private final String symptoms;

    public DailyTrackingRequest(String trackDate, double waterIntakeL, int mealsCount,
                                int workoutMinutes, String mood, String symptoms) {
        this.trackDate = trackDate;
        this.waterIntakeL = waterIntakeL;
        this.mealsCount = mealsCount;
        this.workoutMinutes = workoutMinutes;
        this.mood = mood;
        this.symptoms = symptoms;
    }
}