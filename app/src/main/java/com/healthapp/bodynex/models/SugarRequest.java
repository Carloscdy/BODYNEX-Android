package com.healthapp.bodynex.models;

public class SugarRequest {
    private final int sugarLevel;
    private final String context;

    public SugarRequest(int sugarLevel, String context) {
        this.sugarLevel = sugarLevel;
        this.context = context;
    }
}