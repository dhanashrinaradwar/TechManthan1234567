package com.example.techmanthan;

public class student {
    private String name, rollNo, branch, email, phone;

    public student() {} // Required for Firebase

    public student(String name, String rollNo, String branch, String email, String phone) {
        this.name = name;
        this.rollNo = rollNo;
        this.branch = branch;
        this.email = email;
        this.phone = phone;
    }

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRollNo() { return rollNo; }
    public String getBranch() { return branch; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
}