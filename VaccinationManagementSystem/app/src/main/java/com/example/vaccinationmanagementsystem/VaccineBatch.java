package com.example.vaccinationmanagementsystem;

public class VaccineBatch {
    private int id;
    private int vaccineId;
    private String batchNumber;
    private int quantity;
    private String receivedDate;
    private String expiryDate;
    private int centerId;
    private int usedQuantity;
    private int wastedQuantity;
    private String wastageReason;
    
    // For display purposes
    private String vaccineName;
    private String centerName;

    // Constructor mặc định
    public VaccineBatch() {}

    // Constructor đầy đủ
    public VaccineBatch(int vaccineId, String batchNumber, int quantity,
                       String receivedDate, String expiryDate, int centerId) {
        this.vaccineId = vaccineId;
        this.batchNumber = batchNumber;
        this.quantity = quantity;
        this.receivedDate = receivedDate;
        this.expiryDate = expiryDate;
        this.centerId = centerId;
        this.usedQuantity = 0;
        this.wastedQuantity = 0;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getVaccineId() {
        return vaccineId;
    }

    public void setVaccineId(int vaccineId) {
        this.vaccineId = vaccineId;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getReceivedDate() {
        return receivedDate;
    }

    public void setReceivedDate(String receivedDate) {
        this.receivedDate = receivedDate;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

    public int getCenterId() {
        return centerId;
    }

    public void setCenterId(int centerId) {
        this.centerId = centerId;
    }

    public int getUsedQuantity() {
        return usedQuantity;
    }

    public void setUsedQuantity(int usedQuantity) {
        this.usedQuantity = usedQuantity;
    }

    public int getWastedQuantity() {
        return wastedQuantity;
    }

    public void setWastedQuantity(int wastedQuantity) {
        this.wastedQuantity = wastedQuantity;
    }

    public String getWastageReason() {
        return wastageReason;
    }

    public void setWastageReason(String wastageReason) {
        this.wastageReason = wastageReason;
    }

    public String getVaccineName() {
        return vaccineName;
    }

    public void setVaccineName(String vaccineName) {
        this.vaccineName = vaccineName;
    }

    public String getCenterName() {
        return centerName;
    }

    public void setCenterName(String centerName) {
        this.centerName = centerName;
    }

    // Helper methods
    public int getAvailableQuantity() {
        return quantity - usedQuantity - wastedQuantity;
    }

    public boolean isExpired() {
        if (expiryDate == null || expiryDate.isEmpty()) {
            return false;
        }
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
            java.util.Date expiry = sdf.parse(expiryDate);
            java.util.Date today = new java.util.Date();
            return today.after(expiry);
        } catch (Exception e) {
            return false;
        }
    }

    public int getDaysUntilExpiry() {
        if (expiryDate == null || expiryDate.isEmpty()) {
            return 999;
        }
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
            java.util.Date expiry = sdf.parse(expiryDate);
            java.util.Date today = new java.util.Date();
            long diff = expiry.getTime() - today.getTime();
            return (int) (diff / (1000 * 60 * 60 * 24));
        } catch (Exception e) {
            return 999;
        }
    }

    public double getWastageRate() {
        if (quantity == 0) return 0;
        return (wastedQuantity * 100.0) / quantity;
    }

    public double getUsageRate() {
        if (quantity == 0) return 0;
        return (usedQuantity * 100.0) / quantity;
    }

    @Override
    public String toString() {
        return batchNumber + " - Còn " + getAvailableQuantity() + "/" + quantity;
    }
}


