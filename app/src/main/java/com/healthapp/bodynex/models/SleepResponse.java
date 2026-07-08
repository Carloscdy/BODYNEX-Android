package com.healthapp.bodynex.models;

public class SleepResponse {
    private Long id;
    private String sleepDate;
    private String sleepStart;
    private String sleepEnd;
    private int totalMinutes;
    private int deepSleepMinutes;
    private int lightSleepMinutes;
    private int remSleepMinutes;
    private int awakeMinutes;
    private int sleepScore;
    private String quality;
    private String source;

    public Long getId() { return id; }
    public String getSleepDate() { return sleepDate; }
    public int getTotalMinutes() { return totalMinutes; }
    public int getDeepSleepMinutes() { return deepSleepMinutes; }
    public int getLightSleepMinutes() { return lightSleepMinutes; }
    public int getRemSleepMinutes() { return remSleepMinutes; }
    public int getAwakeMinutes() { return awakeMinutes; }
    public int getSleepScore() { return sleepScore; }
    public String getQuality() { return quality; }
    public String getSource() { return source; }
}
