package com.healthapp.bodynex.models;

public class HealthProfileRequest {
    private final double heightCm;
    private final double weightKg;
    private final int age;
    private final String gender;
    private final String bloodGroup;
    private final String existingDiseases;

    public HealthProfileRequest(double heightCm, double weightKg, int age,
                                String gender, String bloodGroup, String existingDiseases) {
        this.heightCm = heightCm;
        this.weightKg = weightKg;
        this.age = age;
        this.gender = gender;
        this.bloodGroup = bloodGroup;
        this.existingDiseases = existingDiseases;
    }
}
