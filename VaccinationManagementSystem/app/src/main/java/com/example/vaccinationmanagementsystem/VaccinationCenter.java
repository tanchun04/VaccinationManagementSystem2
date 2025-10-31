package com.example.vaccinationmanagementsystem;

public class VaccinationCenter {
    private int id;
    private String name;
    private String address;
    private String district;
    private String phone;
    private String operatingHours;
    private int dailyCapacity;
    private boolean isActive;
    private String createdAt;
    private double latitude;
    private double longitude;

    // Constructor mặc định
    public VaccinationCenter() {}

    // Constructor đầy đủ
    public VaccinationCenter(String name, String address, String district, String phone,
                           String operatingHours, int dailyCapacity) {
        this.name = name;
        this.address = address;
        this.district = district;
        this.phone = phone;
        this.operatingHours = operatingHours;
        this.dailyCapacity = dailyCapacity;
        this.isActive = true;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getOperatingHours() {
        return operatingHours;
    }

    public void setOperatingHours(String operatingHours) {
        this.operatingHours = operatingHours;
    }

    public int getDailyCapacity() {
        return dailyCapacity;
    }

    public void setDailyCapacity(int dailyCapacity) {
        this.dailyCapacity = dailyCapacity;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    @Override
    public String toString() {
        return name + " - " + district;
    }
}


