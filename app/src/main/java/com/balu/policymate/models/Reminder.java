package com.balu.policymate.models;

public class Reminder {

    private long id;
    private long policyId;

    private String reminderDate;
    private String reminderType;
    private String channel;
    private String status;
    private String createdAt;

    // Empty constructor
    public Reminder() {
    }

    // Constructor for creating a new reminder
    public Reminder(
            long policyId,
            String reminderDate,
            String reminderType,
            String channel,
            String status
    ) {
        this.policyId = policyId;
        this.reminderDate = reminderDate;
        this.reminderType = reminderType;
        this.channel = channel;
        this.status = status;
    }

    // Complete constructor
    public Reminder(
            long id,
            long policyId,
            String reminderDate,
            String reminderType,
            String channel,
            String status,
            String createdAt
    ) {
        this.id = id;
        this.policyId = policyId;
        this.reminderDate = reminderDate;
        this.reminderType = reminderType;
        this.channel = channel;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters and Setters

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getPolicyId() {
        return policyId;
    }

    public void setPolicyId(long policyId) {
        this.policyId = policyId;
    }

    public String getReminderDate() {
        return reminderDate;
    }

    public void setReminderDate(String reminderDate) {
        this.reminderDate = reminderDate;
    }

    public String getReminderType() {
        return reminderType;
    }

    public void setReminderType(String reminderType) {
        this.reminderType = reminderType;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}