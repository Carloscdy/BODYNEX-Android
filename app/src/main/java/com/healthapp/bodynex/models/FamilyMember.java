package com.healthapp.bodynex.models;

import java.io.Serializable;

public class FamilyMember implements Serializable {
    private String name;
    private String relationship;
    private int age;
    private String gender;
    private float bmi;
    private String bmiStatus;
    private float sleepHours;
    private String waterIntake;
    private int steps;
    private int healthScore;
    private String status;

    public FamilyMember(String name, String relationship, int age, String gender, float bmi, String bmiStatus, float sleepHours, String waterIntake, int steps, int healthScore, String status) {
        this.name = name;
        this.relationship = relationship;
        this.age = age;
        this.gender = gender;
        this.bmi = bmi;
        this.bmiStatus = bmiStatus;
        this.sleepHours = sleepHours;
        this.waterIntake = waterIntake;
        this.steps = steps;
        this.healthScore = healthScore;
        this.status = status;
    }

    public String getName() { return name; }
    public String getRelationship() { return relationship; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
    public float getBmi() { return bmi; }
    public String getBmiStatus() { return bmiStatus; }
    public float getSleepHours() { return sleepHours; }
    public String getWaterIntake() { return waterIntake; }
    public int getSteps() { return steps; }
    public int getHealthScore() { return healthScore; }
    public String getStatus() { return status; }
}