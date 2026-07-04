package com.healthapp.bodynex.models;

public class BpResponse {
    private Long id;
    private int systolic;
    private int diastolic;
    private Integer pulse;
    private String status;
    private String recordedAt;

    public Long getId() { return id; }
    public int getSystolic() { return systolic; }
    public int getDiastolic() { return diastolic; }
    public String getStatus() { return status; }
    public String getRecordedAt() { return recordedAt; }
}