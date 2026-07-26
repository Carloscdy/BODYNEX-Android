package com.healthapp.bodynex.models;

public class ChangePasswordRequestModel {
    private String currentPassword;
    private String newPassword;
    public ChangePasswordRequestModel(String currentPassword, String newPassword) {
        this.currentPassword = currentPassword;
        this.newPassword = newPassword;
    }
}