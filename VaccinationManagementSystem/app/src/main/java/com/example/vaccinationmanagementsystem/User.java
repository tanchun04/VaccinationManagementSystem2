package com.example.vaccinationmanagementsystem;

public class User {
    // Role constants
    public static final String ROLE_CITIZEN = "citizen";
    public static final String ROLE_CLINIC = "clinic";
    public static final String ROLE_ADMIN = "admin";
    
    private int id;
    private String username;
    private String email;
    private String password;
    private String fullName;
    private String phoneNumber;
    private String dateOfBirth;
    private String address;
    private String role; // "citizen", "clinic", or "admin"
    private String createdAt;
    
    // Clinic-specific fields (only for clinic role)
    private String clinicName;
    private String clinicLicense;
    private int clinicCapacity;
    
    // Risk profile for smart allocation
    private boolean isHighRisk;
    private String medicalConditions; // JSON array of conditions
    private String district; // For location-based optimization

    // Constructor mặc định
    public User() {}

    // Constructor đầy đủ
    public User(String username, String email, String password, String fullName, 
                String phoneNumber, String dateOfBirth, String address, String role) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.dateOfBirth = dateOfBirth;
        this.address = address;
        this.role = role;
    }

    // Getters và Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    // Clinic-specific getters and setters
    public String getClinicName() {
        return clinicName;
    }

    public void setClinicName(String clinicName) {
        this.clinicName = clinicName;
    }

    public String getClinicLicense() {
        return clinicLicense;
    }

    public void setClinicLicense(String clinicLicense) {
        this.clinicLicense = clinicLicense;
    }

    public int getClinicCapacity() {
        return clinicCapacity;
    }

    public void setClinicCapacity(int clinicCapacity) {
        this.clinicCapacity = clinicCapacity;
    }

    // Risk profile getters and setters
    public boolean isHighRisk() {
        return isHighRisk;
    }

    public void setHighRisk(boolean highRisk) {
        isHighRisk = highRisk;
    }

    public String getMedicalConditions() {
        return medicalConditions;
    }

    public void setMedicalConditions(String medicalConditions) {
        this.medicalConditions = medicalConditions;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    // Helper methods for role checking
    public boolean isCitizen() {
        return ROLE_CITIZEN.equals(role);
    }

    public boolean isClinic() {
        return ROLE_CLINIC.equals(role);
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    // Calculate age from dateOfBirth
    public int getAge() {
        if (dateOfBirth == null || dateOfBirth.isEmpty()) {
            return 0;
        }
        try {
            // Assuming format: dd/MM/yyyy or yyyy-MM-dd
            String[] parts = dateOfBirth.split("/|-");
            int birthYear;
            if (parts.length == 3) {
                if (parts[0].length() == 4) {
                    birthYear = Integer.parseInt(parts[0]); // yyyy-MM-dd
                } else {
                    birthYear = Integer.parseInt(parts[2]); // dd/MM/yyyy
                }
                int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
                return currentYear - birthYear;
            }
        } catch (Exception e) {
            return 0;
        }
        return 0;
    }

    // Calculate priority score for smart allocation
    public int calculatePriorityScore() {
        int priority = 0;
        
        // Age-based priority
        int age = getAge();
        if (age > 65) priority += 50;        // Elderly
        else if (age < 5) priority += 40;     // Young children
        else if (age >= 60) priority += 30;   // Senior
        
        // Medical risk
        if (isHighRisk) priority += 30;
        
        // Healthcare workers (clinic role)
        if (isClinic()) priority += 20;
        
        return priority;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", fullName='" + fullName + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", role='" + role + '\'' +
                ", district='" + district + '\'' +
                '}';
    }
}

