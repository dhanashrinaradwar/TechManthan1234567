package com.example.techmanthan;
import java.io.Serializable;

public class Events implements Serializable {
    private String title, date, branch, description, price, documentId;
    private int imageResourceId;

    public Events() {} // Required for Firebase

    public Events(String title, String date, String branch, String description, String price, int imageResourceId, String documentId) {
        this.title = title;
        this.date = date;
        this.branch = branch;
        this.description = description;
        this.price = price;
        this.imageResourceId = imageResourceId;
        this.documentId = documentId;
    }

    // Getters and Setters
    public String getTitle() { return title; }
    public String getBranch() { return branch; }
    public String getDocumentId() { return documentId; }
    public String getDate() { return date; }
    public String getDescription() { return description; }
    public String getPrice() { return price; }
    public int getImageResourceId() { return imageResourceId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }
}