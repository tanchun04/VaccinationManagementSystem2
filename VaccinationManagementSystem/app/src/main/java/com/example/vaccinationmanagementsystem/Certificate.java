package com.example.vaccinationmanagementsystem;

public class Certificate {
    private int id;
    private int userId;
    private String certificateNumber;
    private String issueDate;
    private String expiryDate;
    private String issuingAuthority;
    private String qrCode;

    // Constructor mặc định
    public Certificate() {}

    // Constructor đầy đủ
    public Certificate(String certificateNumber, String issueDate, String expiryDate, 
                      String issuingAuthority, String qrCode) {
        this.certificateNumber = certificateNumber;
        this.issueDate = issueDate;
        this.expiryDate = expiryDate;
        this.issuingAuthority = issuingAuthority;
        this.qrCode = qrCode;
    }

    // Getters và Setters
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

    public String getCertificateNumber() {
        return certificateNumber;
    }

    public void setCertificateNumber(String certificateNumber) {
        this.certificateNumber = certificateNumber;
    }

    public String getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(String issueDate) {
        this.issueDate = issueDate;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getIssuingAuthority() {
        return issuingAuthority;
    }

    public void setIssuingAuthority(String issuingAuthority) {
        this.issuingAuthority = issuingAuthority;
    }

    public String getQrCode() {
        return qrCode;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    @Override
    public String toString() {
        return "Certificate{" +
                "id=" + id +
                ", certificateNumber='" + certificateNumber + '\'' +
                ", issueDate='" + issueDate + '\'' +
                ", expiryDate='" + expiryDate + '\'' +
                ", issuingAuthority='" + issuingAuthority + '\'' +
                ", qrCode='" + qrCode + '\'' +
                '}';
    }
}

