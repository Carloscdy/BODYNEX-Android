package com.healthapp.bodynex.models;

public class ReminderRequestModel {
    private String type;
    private boolean enabled;
    private Integer intervalHours;
    private Integer hour;
    private Integer minute;
    private String daysCsv;

    public ReminderRequestModel(String type, boolean enabled, Integer intervalHours,
                                Integer hour, Integer minute, String daysCsv) {
        this.type = type;
        this.enabled = enabled;
        this.intervalHours = intervalHours;
        this.hour = hour;
        this.minute = minute;
        this.daysCsv = daysCsv;
    }
}