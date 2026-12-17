package com.balu.policymate.models;

public class Payment {

    private long id;
    private long policyId;

    private double amount;
    private String paymentDate;
    private String paymentMode;
    private String notes;
    private String createdAt;

    // Empty constructor
    public Payment() {
    }

    // Constructor for creating a new payment
    public Payment(
            long policyId,
            double amount,
            String paymentDate,
            String paymentMode,
            String notes
    ) {
        this.policyId = policyId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMode = paymentMode;
        this.notes = notes;
    }

    // Complete constructor
    public Payment(
            long id,
            long policyId,
            double amount,
            String paymentDate,
            String paymentMode,
            String notes,
            String createdAt
    ) {
        this.id = id;
        this.policyId = policyId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMode = paymentMode;
        this.notes = notes;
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

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(String paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}