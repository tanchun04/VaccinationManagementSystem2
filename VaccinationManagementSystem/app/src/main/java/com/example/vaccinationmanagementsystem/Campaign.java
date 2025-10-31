package com.example.vaccinationmanagementsystem;

public class Campaign {
    private int id;
    private String name;
    private String description;
    private String vaccineType; // Type of vaccine for this campaign
    private String startDate;
    private String endDate;
    private String targetAgeGroup; // e.g., "0-5", "18-59", "60+"
    private String targetGroup; // General target description
    private boolean targetHighRisk;
    private int targetGoal; // Number of people to vaccinate
    private int currentCount; // Current vaccination count
    private String status; // "active", "completed", "cancelled"
    private int createdBy; // Admin user ID
    private String createdAt;

    // Constructor mặc định
    public Campaign() {}

    // Constructor đầy đủ
    public Campaign(String name, String description, String startDate, String endDate,
                   String targetAgeGroup, boolean targetHighRisk) {
        this.name = name;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.targetAgeGroup = targetAgeGroup;
        this.targetHighRisk = targetHighRisk;
        this.status = "active";
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getTargetAgeGroup() {
        return targetAgeGroup;
    }

    public void setTargetAgeGroup(String targetAgeGroup) {
        this.targetAgeGroup = targetAgeGroup;
    }

    public boolean isTargetHighRisk() {
        return targetHighRisk;
    }

    public void setTargetHighRisk(boolean targetHighRisk) {
        this.targetHighRisk = targetHighRisk;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getVaccineType() {
        return vaccineType;
    }

    public void setVaccineType(String vaccineType) {
        this.vaccineType = vaccineType;
    }

    public String getTargetGroup() {
        return targetGroup;
    }

    public void setTargetGroup(String targetGroup) {
        this.targetGroup = targetGroup;
    }

    public int getTargetGoal() {
        return targetGoal;
    }

    public void setTargetGoal(int targetGoal) {
        this.targetGoal = targetGoal;
    }

    public int getCurrentCount() {
        return currentCount;
    }

    public void setCurrentCount(int currentCount) {
        this.currentCount = currentCount;
    }

    // Helper methods
    public boolean isActive() {
        return "active".equals(status);
    }

    public boolean isCompleted() {
        return "completed".equals(status);
    }
    
    public double getProgressPercentage() {
        if (targetGoal == 0) return 0;
        return (currentCount * 100.0) / targetGoal;
    }

    @Override
    public String toString() {
        return name + " (" + status + ")";
    }
}

