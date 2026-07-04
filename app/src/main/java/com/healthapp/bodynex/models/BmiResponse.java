package com.healthapp.bodynex.models;

public class BmiResponse {
    private Long id;
    private double heightCm;
    private double weightKg;
    private double bmiValue;
    private String category;
    private String recordDate;

    public Long getId() { return id; }
    public double getHeightCm() { return heightCm; }
    public double getWeightKg() { return weightKg; }
    public double getBmiValue() { return bmiValue; }
    public String getCategory() { return category; }
    public String getRecordDate() { return recordDate; }
}