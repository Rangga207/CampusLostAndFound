package com.mobappdev.campuslostandfound;

import com.google.firebase.Timestamp;

public class User {
    private String fullName;
    private String studentId;
    private String email;
    private String major;
    private Timestamp createdAt;

    //lets Firestore create a blank object and fill it when reading data, except the pw
    public User() {
    }

    public User(String fullName, String studentId, String email, String major, Timestamp createdAt) {
        this.fullName = fullName;
        this.studentId = studentId;
        this.email = email;
        this.major = major;
        this.createdAt = createdAt;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}