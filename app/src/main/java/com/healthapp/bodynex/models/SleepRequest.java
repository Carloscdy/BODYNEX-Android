package com.healthapp.bodynex.models;

public class SleepRequest {
    private final String sleepStart;   // ISO local date-time
    private final String sleepEnd;
    private final String source;

    public SleepRequest(String sleepStart, String sleepEnd, String source) {
        this.sleepStart = sleepStart;
        this.sleepEnd = sleepEnd;
        this.source = source;
    }
}
