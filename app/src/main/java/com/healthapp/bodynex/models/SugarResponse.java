package com.healthapp.bodynex.models;

public class SugarResponse {
    private Long id;
    private int sugarLevel;
    private String context;
    private String status;
    private String recordedAt;

    public Long getId() { return id; }
    public int getSugarLevel() { return sugarLevel; }
    public String getContext() { return context; }
    public String getStatus() { return status; }
    public String getRecordedAt() { return recordedAt; }
}
