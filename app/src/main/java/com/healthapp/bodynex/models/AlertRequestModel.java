package com.healthapp.bodynex.models;

public class AlertRequestModel {
    private Long familyMemberId;
    private String message;
    public AlertRequestModel(Long familyMemberId, String message) {
        this.familyMemberId = familyMemberId; this.message = message;
    }
}