package com.example.vaccinationmanagementsystem;

public class Vaccine {
    private int id;
    private String name;
    private String description;
    private String manufacturer;
    private int stockQuantity;
    private double price;
    private String createdAt;

    // Constructor mặc định
    public Vaccine() {}

    // Constructor đầy đủ
    public Vaccine(String name, String description, String manufacturer, int stockQuantity, String createdAt) {
        this.name = name;
        this.description = description;
        this.manufacturer = manufacturer;
        this.stockQuantity = stockQuantity;
        this.createdAt = createdAt;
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

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}