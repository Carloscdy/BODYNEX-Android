package com.healthapp.bodynex.models;

public class WalkingSessionRequestModel {
    private Integer durationSeconds;
    private Integer steps;
    private Double distanceKm;
    private Double caloriesBurned;
    private String routePolyline;

    public WalkingSessionRequestModel(Integer durationSeconds, Integer steps,
                                      Double distanceKm, Double caloriesBurned, String routePolyline) {
        this.durationSeconds = durationSeconds;
        this.steps = steps;
        this.distanceKm = distanceKm;
        this.caloriesBurned = caloriesBurned;
        this.routePolyline = routePolyline;
    }
}