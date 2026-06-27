package com.healthapp.bodynex.models;

public class LoginResponse {
    private String token;
    private String tokenType;
    private Long userId;
    private String fullName;
    private String email;
    private String role;
    private boolean profileComplete;

    public String getToken() { return token; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public boolean isProfileComplete() { return profileComplete; }
}
