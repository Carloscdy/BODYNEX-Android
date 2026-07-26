package com.healthapp.bodynex.models;

public class AccountModel {
    private Long id;
    private String fullName;
    private String email;
    private String profileImage;
    private Double heightCm;
    private Double weightKg;
    private Integer age;
    private String gender;
    private String bloodGroup;
    private String existingDiseases;
    private Double bmiValue;
    private String bmiCategory;
    private String memberSince;

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getProfileImage() { return profileImage; }
    public Double getHeightCm() { return heightCm; }
    public Double getWeightKg() { return weightKg; }
    public Integer getAge() { return age; }
    public String getGender() { return gender; }
    public String getBloodGroup() { return bloodGroup; }
    public String getExistingDiseases() { return existingDiseases; }
    public Double getBmiValue() { return bmiValue; }
    public String getBmiCategory() { return bmiCategory; }
    public String getMemberSince() { return memberSince; }
}
