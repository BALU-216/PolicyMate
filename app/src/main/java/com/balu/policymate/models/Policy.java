package com.balu.policymate.models;

public class Policy {

    private String insurerCode;
    private String vehicleType;
    private String vehicleNumber;
    private String insuranceSubtype;
    private String propertyLocation;
    private String notes;
    private long id;
    private long customerId;

    private String policyNumber;
    private String policyType;
    private String insurer;

    private double premiumAmount;
    private String premiumFrequency;

    private String startDate;
    private String nextDueDate;

    private String policyTerm;
    private String status;
    private String nominee;

    private String createdAt;
    private String updatedAt;

    // Empty constructor
    public Policy() {
    }

    // Constructor for creating a new policy
    public Policy(
            long customerId,
            String policyNumber,
            String policyType,
            String insurer,
            double premiumAmount,
            String premiumFrequency,
            String startDate,
            String nextDueDate,
            String policyTerm,
            String status,
            String nominee
    ) {
        this.customerId = customerId;
        this.policyNumber = policyNumber;
        this.policyType = policyType;
        this.insurer = insurer;
        this.premiumAmount = premiumAmount;
        this.premiumFrequency = premiumFrequency;
        this.startDate = startDate;
        this.nextDueDate = nextDueDate;
        this.policyTerm = policyTerm;
        this.status = status;
        this.nominee = nominee;
    }

    // Complete constructor
    public Policy(
            long id,
            long customerId,
            String policyNumber,
            String policyType,
            String insurer,
            double premiumAmount,
            String premiumFrequency,
            String startDate,
            String nextDueDate,
            String policyTerm,
            String status,
            String nominee,
            String createdAt,
            String updatedAt
    ) {
        this.id = id;
        this.customerId = customerId;
        this.policyNumber = policyNumber;
        this.policyType = policyType;
        this.insurer = insurer;
        this.premiumAmount = premiumAmount;
        this.premiumFrequency = premiumFrequency;
        this.startDate = startDate;
        this.nextDueDate = nextDueDate;
        this.policyTerm = policyTerm;
        this.status = status;
        this.nominee = nominee;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters

    public String getInsurerCode() {
        return insurerCode;
    }

    public void setInsurerCode(String insurerCode) {
        this.insurerCode = insurerCode;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public String getInsuranceSubtype() {
        return insuranceSubtype;
    }

    public void setInsuranceSubtype(String insuranceSubtype) {
        this.insuranceSubtype = insuranceSubtype;
    }

    public String getPropertyLocation() {
        return propertyLocation;
    }

    public void setPropertyLocation(String propertyLocation) {
        this.propertyLocation = propertyLocation;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public void setPolicyNumber(String policyNumber) {
        this.policyNumber = policyNumber;
    }

    public String getPolicyType() {
        return policyType;
    }

    public void setPolicyType(String policyType) {
        this.policyType = policyType;
    }

    public String getInsurer() {
        return insurer;
    }

    public void setInsurer(String insurer) {
        this.insurer = insurer;
    }

    public double getPremiumAmount() {
        return premiumAmount;
    }

    public void setPremiumAmount(double premiumAmount) {
        this.premiumAmount = premiumAmount;
    }

    public String getPremiumFrequency() {
        return premiumFrequency;
    }

    public void setPremiumFrequency(String premiumFrequency) {
        this.premiumFrequency = premiumFrequency;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getNextDueDate() {
        return nextDueDate;
    }

    public void setNextDueDate(String nextDueDate) {
        this.nextDueDate = nextDueDate;
    }

    public String getPolicyTerm() {
        return policyTerm;
    }

    public void setPolicyTerm(String policyTerm) {
        this.policyTerm = policyTerm;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNominee() {
        return nominee;
    }

    public void setNominee(String nominee) {
        this.nominee = nominee;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}