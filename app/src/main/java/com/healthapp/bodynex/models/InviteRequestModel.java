package com.healthapp.bodynex.models;

public class InviteRequestModel {
    private String email;
    private String relation;
    public InviteRequestModel(String email, String relation) {
        this.email = email; this.relation = relation;
    }
}
