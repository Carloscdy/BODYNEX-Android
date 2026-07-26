package com.healthapp.bodynex.models;

import java.util.Locale;

public class ReminderModel {
    private Long id;
    private String type;
    private boolean enabled;
    private Integer intervalHours;
    private Integer hour;
    private Integer minute;
    private String daysCsv;

    public ReminderModel() {}

    public Long getId() { return id; }
    public String getType() { return type; }
    public boolean isEnabled() { return enabled; }
    public Integer getIntervalHours() { return intervalHours; }
    public Integer getHour() { return hour; }
    public Integer getMinute() { return minute; }
    public String getDaysCsv() { return daysCsv; }

    public void setId(Long id) { this.id = id; }
    public void setType(String type) { this.type = type; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void setIntervalHours(Integer v) { this.intervalHours = v; }
    public void setHour(Integer v) { this.hour = v; }
    public void setMinute(Integer v) { this.minute = v; }
    public void setDaysCsv(String v) { this.daysCsv = v; }

    public boolean isInterval() { return "WATER".equals(type) || "SCREEN_BREAK".equals(type); }
    public boolean isAlarm() { return "MEDICINE".equals(type); }

    public String title() {
        switch (type == null ? "" : type) {
            case "WATER": return "Water Reminder";
            case "MEDICINE": return "Medicine Reminder";
            case "WALK": return "Walk Reminder";
            case "SCREEN_BREAK": return "Screen Break Reminder";
            case "SLEEP": return "Sleep Reminder";
            default: return "Reminder";
        }
    }

    public String message() {
        switch (type == null ? "" : type) {
            case "WATER": return "Time to drink water. Stay hydrated!";
            case "MEDICINE": return "Time to take your medicine.";
            case "WALK": return "Time for a walk. Get moving!";
            case "SCREEN_BREAK": return "You've been on screen a while. Take a short break.";
            case "SLEEP": return "It's time to wind down for sleep.";
            default: return "Reminder";
        }
    }

    public String subtitle() {
        String timing;
        if (isInterval()) {
            int iv = intervalHours == null ? 1 : intervalHours;
            timing = "Every " + iv + " hour" + (iv > 1 ? "s" : "");
        } else {
            int h = hour == null ? 0 : hour, m = minute == null ? 0 : minute;
            String ampm = h >= 12 ? "PM" : "AM";
            int h12 = h % 12; if (h12 == 0) h12 = 12;
            timing = String.format(Locale.getDefault(), "%02d:%02d %s", h12, m, ampm);
        }
        return timing + " · " + daysText();
    }

    private String daysText() {
        if (daysCsv == null || daysCsv.trim().isEmpty()) return "Everyday";
        String[] parts = daysCsv.split(",");
        if (parts.length >= 7) return "Everyday";
        String[] names = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            try {
                int d = Integer.parseInt(p.trim());
                if (d >= 1 && d <= 7) {
                    if (sb.length() > 0) sb.append(", ");
                    sb.append(names[d - 1]);
                }
            } catch (Exception ignored) {}
        }
        return sb.length() == 0 ? "Everyday" : sb.toString();
    }
}
