package com.example.vaccinationmanagementsystem;

public class TimeSlot {
    private int id;
    private int centerId;
    private String date;
    private String timeSlot; // e.g., "08:00-09:00"
    private int maxCapacity;
    private int currentBookings;
    private boolean isActive;
    
    // For display purposes
    private String centerName;

    // Constructor mặc định
    public TimeSlot() {}

    // Constructor đầy đủ
    public TimeSlot(int centerId, String date, String timeSlot, int maxCapacity) {
        this.centerId = centerId;
        this.date = date;
        this.timeSlot = timeSlot;
        this.maxCapacity = maxCapacity;
        this.currentBookings = 0;
        this.isActive = true;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCenterId() {
        return centerId;
    }

    public void setCenterId(int centerId) {
        this.centerId = centerId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(int maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    public int getCurrentBookings() {
        return currentBookings;
    }

    public void setCurrentBookings(int currentBookings) {
        this.currentBookings = currentBookings;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getCenterName() {
        return centerName;
    }

    public void setCenterName(String centerName) {
        this.centerName = centerName;
    }

    // Helper methods
    public boolean isAvailable() {
        return isActive && currentBookings < maxCapacity;
    }

    public int getAvailableSlots() {
        return maxCapacity - currentBookings;
    }

    public double getOccupancyRate() {
        if (maxCapacity == 0) return 0;
        return (currentBookings * 100.0) / maxCapacity;
    }
    
    // Alias methods for compatibility
    public String getTimeRange() {
        return timeSlot;
    }
    
    public void setTimeRange(String timeRange) {
        this.timeSlot = timeRange;
    }
    
    public int getCapacity() {
        return maxCapacity;
    }
    
    public void setCapacity(int capacity) {
        this.maxCapacity = capacity;
    }
    
    public int getBookedCount() {
        return currentBookings;
    }
    
    public void setBookedCount(int bookedCount) {
        this.currentBookings = bookedCount;
    }

    @Override
    public String toString() {
        return timeSlot + " (" + getAvailableSlots() + "/" + maxCapacity + " còn trống)";
    }
}

