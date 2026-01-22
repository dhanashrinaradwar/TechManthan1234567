package com.example.techmanthan;

import java.io.Serializable;

// Implement Serializable to allow passing Event objects between activities.
public class Events implements Serializable {
    private String title;
    private String date;
    private String branch;
    private String description; // Added for more detail
    private int imageResourceId;

    public Events(String title, String date, String branch, String description, int imageResourceId) {
        this.title = title;
        this.date = date;
        this.branch = branch;
        this.description = description;
        this.imageResourceId = imageResourceId;
    }

    // --- Getters ---
    public String getTitle() {
        return title;
    }

    public String getDate() {
        return date;
    }

    public String getBranch() {
        return branch;
    }

    public String getDescription() {
        return description;
    }

    public int getImageResourceId() {
        return imageResourceId;
    }
}

