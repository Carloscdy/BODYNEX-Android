package com.healthapp.bodynex.models;

public class BpRequest {
    private final int systolic;
    private final int diastolic;
    private final Integer pulse;

    public BpRequest(int systolic, int diastolic, Integer pulse) {
        this.systolic = systolic;
        this.diastolic = diastolic;
        this.pulse = pulse;
    }
}
