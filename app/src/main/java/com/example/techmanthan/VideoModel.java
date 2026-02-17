package com.example.techmanthan;

public class VideoModel {
    private String title, url, id;

    public VideoModel() {} // Required

    public VideoModel(String title, String url, String id) {
        this.title = title;
        this.url = url;
        this.id = id;
    }

    public String getTitle() { return title; }
    public String getUrl() { return url; }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
}