package com.balu.policymate.models;

public class Customer {

    private long id;
    private long agentId;
    private String name;
    private String mobile;
    private String email;
    private String address;
    private String notes;
    private String createdAt;
    private String updatedAt;

    private String panNumber;

    // Empty constructor
    public Customer() {
    }

    // Constructor for creating a new customer
    public Customer(long agentId, String name, String mobile,
                    String email, String address, String notes) {

        this.agentId = agentId;
        this.name = name;
        this.mobile = mobile;
        this.email = email;
        this.address = address;
        this.notes = notes;
    }

    // Complete constructor
    public Customer(long id, long agentId, String name, String mobile,
                    String email, String address, String notes,
                    String createdAt, String updatedAt) {

        this.id = id;
        this.agentId = agentId;
        this.name = name;
        this.mobile = mobile;
        this.email = email;
        this.address = address;
        this.notes = notes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters

    public long getId() {
        return id;
    }

    public String getPanNumber() {
        return panNumber;
    }

    public void setPanNumber(String panNumber) {
        this.panNumber = panNumber;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getAgentId() {
        return agentId;
    }

    public void setAgentId(long agentId) {
        this.agentId = agentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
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

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}