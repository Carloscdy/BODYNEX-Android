package com.healthapp.bodynex.models;

public class BmiRequest {
    private final double heightCm;
    private final double weightKg;

    public BmiRequest(double heightCm, double weightKg) {
        this.heightCm = heightCm;
        this.weightKg = weightKg;
    }
}