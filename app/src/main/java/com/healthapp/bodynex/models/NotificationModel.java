package com.healthapp.bodynex.models;

public class NotificationModel {
    private Long id;
    private String title;
    private String message;
    private String type;
    private Boolean isRead;
    private String sentAt;

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getType() { return type; }
    public Boolean getIsRead() { return isRead; }
    public String getSentAt() { return sentAt; }
}