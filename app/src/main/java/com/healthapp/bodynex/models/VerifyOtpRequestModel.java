package com.healthapp.bodynex.models;

public class VerifyOtpRequestModel {
    private String email;
    private String otp;
    public VerifyOtpRequestModel(String email, String otp) {
        this.email = email; this.otp = otp;
    }
}