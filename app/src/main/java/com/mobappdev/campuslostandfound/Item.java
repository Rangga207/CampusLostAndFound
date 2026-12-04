package com.mobappdev.campuslostandfound;

import com.google.firebase.Timestamp;

public class Item {
    private String itemId;
    private String userId;
    private String reporterName;
    private String reporterEmail;
    private String itemName;
    private String category;
    private String description;
    private String location;
    private Timestamp reportDate;
    private String imageUrl;
    private String reportType; // LOST or FOUND
    private String status;     // ACTIVE, CLAIMED, RETURNED, CLOSED
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Item() {
        // Default constructor for Firestore
    }

    public Item(String itemId, String userId, String reporterName, String reporterEmail,
                String itemName, String category, String description, String location,
                Timestamp reportDate, String imageUrl, String reportType, String status,
                Timestamp createdAt, Timestamp updatedAt) {
        this.itemId = itemId;
        this.userId = userId;
        this.reporterName = reporterName;
        this.reporterEmail = reporterEmail;
        this.itemName = itemName;
        this.category = category;
        this.description = description;
        this.location = location;
        this.reportDate = reportDate;
        this.imageUrl = imageUrl;
        this.reportType = reportType;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getReporterName() {
        return reporterName;
    }

    public void setReporterName(String reporterName) {
        this.reporterName = reporterName;
    }

    public String getReporterEmail() {
        return reporterEmail;
    }

    public void setReporterEmail(String reporterEmail) {
        this.reporterEmail = reporterEmail;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Timestamp getReportDate() {
        return reportDate;
    }

    public void setReportDate(Timestamp reportDate) {
        this.reportDate = reportDate;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
}