package com.healthapp.bodynex.models;

import java.io.Serializable;

public class FamilyMemberModel implements Serializable {
    private Long id;
    private String profileImage;
    private String email;
    private String relation;
    private String status;      // PENDING / ACCEPTED / DECLINED
    private String fullName;
    private Integer age;
    private String gender;
    private Double bmiValue;
    private String bmiCategory;
    private Integer healthScore;
    private String healthStatus;
    private boolean registered;

    public Long getId() { return id; }
    public String getProfileImage() { return profileImage; }
    public String getEmail() { return email; }
    public String getRelation() { return relation; }
    public String getStatus() { return status; }
    public String getFullName() { return fullName; }
    public Integer getAge() { return age; }
    public String getGender() { return gender; }
    public Double getBmiValue() { return bmiValue; }
    public String getBmiCategory() { return bmiCategory; }
    public Integer getHealthScore() { return healthScore; }
    public String getHealthStatus() { return healthStatus; }
    public boolean isRegistered() { return registered; }

    public boolean isAccepted() { return "ACCEPTED".equals(status); }
    public boolean isPending() { return "PENDING".equals(status); }

    public String displayName() {
        if (fullName != null && !fullName.isEmpty()) return fullName;
        if (relation != null && !relation.isEmpty()) return relation;
        return email;
    }
}