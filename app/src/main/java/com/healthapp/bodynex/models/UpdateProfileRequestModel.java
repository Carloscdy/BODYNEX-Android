package com.healthapp.bodynex.models;

public class UpdateProfileRequestModel {
    private String fullName;
    private Double heightCm;
    private Double weightKg;
    private Integer age;
    private String gender;
    private String bloodGroup;
    private String existingDiseases;

    public UpdateProfileRequestModel(String fullName, Double heightCm, Double weightKg,
                                     Integer age, String gender, String bloodGroup,
                                     String existingDiseases) {
        this.fullName = fullName;
        this.heightCm = heightCm;
        this.weightKg = weightKg;
        this.age = age;
        this.gender = gender;
        this.bloodGroup = bloodGroup;
        this.existingDiseases = existingDiseases;
    }
}
