package com.example.techmanthan;

import com.google.firebase.firestore.PropertyName;

public class EventModel {
    private String title, date, price, description, branch, docId, imageUrl;

    // Firebase ke liye empty constructor
    public EventModel() {}

    // Getters aur Setters ke upar @PropertyName lagana zaroori hai

    @PropertyName("title")
    public String getTitle() { return title != null ? title : "No Title"; }
    @PropertyName("title")
    public void setTitle(String title) { this.title = title; }

    @PropertyName("date")
    public String getDate() { return date != null ? date : "No Date"; }
    @PropertyName("date")
    public void setDate(String date) { this.date = date; }

    @PropertyName("price")
    public String getPrice() { return price != null ? price : "0"; }
    @PropertyName("price")
    public void setPrice(String price) { this.price = price; }

    @PropertyName("description")
    public String getDescription() { return description != null ? description : ""; }
    @PropertyName("description")
    public void setDescription(String description) { this.description = description; }

    @PropertyName("branch")
    public String getBranch() { return branch != null ? branch : ""; }
    @PropertyName("branch")
    public void setBranch(String branch) { this.branch = branch; }

    @PropertyName("imageUrl")
    public String getImageUrl() { return imageUrl; }
    @PropertyName("imageUrl")
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    // docId manual set hota hai isliye ispe PropertyName nahi chahiye
    public String getDocId() { return docId; }
    public void setDocId(String docId) { this.docId = docId; }
}