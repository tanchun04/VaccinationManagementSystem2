package com.example.vaccinationmanagementsystem;

public class VaccinationRecord {
    private int id;
    private int userId;
    private String vaccineName;
    private String vaccinationDate;
    private String batchNumber;
    private int doseNumber;
    private int totalDoses;
    private String nextDoseDate;
    private String doctorName;
    private String sideEffects;

    // Constructor mặc định
    public VaccinationRecord() {}

    // Constructor đầy đủ
    public VaccinationRecord(String vaccineName, String vaccinationDate, String batchNumber,
                           int doseNumber, int totalDoses, String nextDoseDate, String doctorName, String sideEffects) {
        this.vaccineName = vaccineName;
        this.vaccinationDate = vaccinationDate;
        this.batchNumber = batchNumber;
        this.doseNumber = doseNumber;
        this.totalDoses = totalDoses;
        this.nextDoseDate = nextDoseDate;
        this.doctorName = doctorName;
        this.sideEffects = sideEffects;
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

    public String getVaccineName() {
        return vaccineName;
    }

    public void setVaccineName(String vaccineName) {
        this.vaccineName = vaccineName;
    }

    public String getVaccinationDate() {
        return vaccinationDate;
    }

    public void setVaccinationDate(String vaccinationDate) {
        this.vaccinationDate = vaccinationDate;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public int getDoseNumber() {
        return doseNumber;
    }

    public void setDoseNumber(int doseNumber) {
        this.doseNumber = doseNumber;
    }

    public int getTotalDoses() {
        return totalDoses;
    }

    public void setTotalDoses(int totalDoses) {
        this.totalDoses = totalDoses;
    }

    public String getNextDoseDate() {
        return nextDoseDate;
    }

    public void setNextDoseDate(String nextDoseDate) {
        this.nextDoseDate = nextDoseDate;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getSideEffects() {
        return sideEffects;
    }

    public void setSideEffects(String sideEffects) {
        this.sideEffects = sideEffects;
    }
}