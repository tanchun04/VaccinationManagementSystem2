package com.example.vaccinationmanagementsystem;

public class NoShowHistory {
    private int id;
    private int userId;
    private int appointmentId;
    private String scheduledDate;
    private String createdAt;
    
    // For display
    private String userName;
    private String vaccineType;

    // Constructor mặc định
    public NoShowHistory() {}

    // Constructor đầy đủ
    public NoShowHistory(int userId, int appointmentId, String scheduledDate) {
        this.userId = userId;
        this.appointmentId = appointmentId;
        this.scheduledDate = scheduledDate;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(String scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getVaccineType() {
        return vaccineType;
    }

    public void setVaccineType(String vaccineType) {
        this.vaccineType = vaccineType;
    }
}


