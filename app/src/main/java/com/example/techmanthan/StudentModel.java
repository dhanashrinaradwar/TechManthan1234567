package com.example.techmanthan;

public class StudentModel {
    private String name, email, phone;

    // Khali constructor Firestore ke liye zaroori hai
    public StudentModel() {}

    public StudentModel(String name, String email, String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
}