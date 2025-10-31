package com.example.vaccinationmanagementsystem;

public class WaitingList {
    private int id;
    private int userId;
    private String vaccineType;
    private int preferredCenterId;
    private String preferredDate;
    private int priorityScore;
    private String addedAt;
    private String status; // "waiting", "notified", "booked", "expired"
    private String notifiedAt;
    
    // For display purposes
    private String userName;
    private String centerName;

    // Constructor mặc định
    public WaitingList() {}

    // Constructor đầy đủ
    public WaitingList(int userId, String vaccineType, int preferredCenterId,
                      String preferredDate, int priorityScore) {
        this.userId = userId;
        this.vaccineType = vaccineType;
        this.preferredCenterId = preferredCenterId;
        this.preferredDate = preferredDate;
        this.priorityScore = priorityScore;
        this.status = "waiting";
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

    public String getVaccineType() {
        return vaccineType;
    }

    public void setVaccineType(String vaccineType) {
        this.vaccineType = vaccineType;
    }

    public int getPreferredCenterId() {
        return preferredCenterId;
    }

    public void setPreferredCenterId(int preferredCenterId) {
        this.preferredCenterId = preferredCenterId;
    }

    public String getPreferredDate() {
        return preferredDate;
    }

    public void setPreferredDate(String preferredDate) {
        this.preferredDate = preferredDate;
    }

    public int getPriorityScore() {
        return priorityScore;
    }

    public void setPriorityScore(int priorityScore) {
        this.priorityScore = priorityScore;
    }

    public String getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(String addedAt) {
        this.addedAt = addedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNotifiedAt() {
        return notifiedAt;
    }

    public void setNotifiedAt(String notifiedAt) {
        this.notifiedAt = notifiedAt;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getCenterName() {
        return centerName;
    }

    public void setCenterName(String centerName) {
        this.centerName = centerName;
    }

    // Alias methods for compatibility
    public int getCenterId() {
        return preferredCenterId;
    }

    public void setCenterId(int centerId) {
        this.preferredCenterId = centerId;
    }

    // Helper methods
    public boolean isWaiting() {
        return "waiting".equals(status);
    }

    public boolean isNotified() {
        return "notified".equals(status);
    }

    @Override
    public String toString() {
        return userName + " - " + vaccineType + " (Priority: " + priorityScore + ")";
    }
}

