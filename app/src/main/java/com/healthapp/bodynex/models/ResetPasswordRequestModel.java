package com.healthapp.bodynex.models;

public class ResetPasswordRequestModel {
    private String email;
    private String otp;
    private String newPassword;
    public ResetPasswordRequestModel(String email, String otp, String newPassword) {
        this.email = email; this.otp = otp; this.newPassword = newPassword;
    }
}
