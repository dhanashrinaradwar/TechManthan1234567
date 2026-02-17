package com.example.techmanthan;

public class GalleryModel {
    private String url, type, id, publicId; // id Firestore ke liye, publicId Cloudinary ke liye

    public GalleryModel() {}

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    // ✅ Yeh method add karein
    public void setDocId(String docId) {
        this.id = docId;
    }

    // ✅ Safety ke liye getter bhi check kar lein
    public String getDocId() {
        return id;
    }

    public String getPublicId() { return publicId; }
    public void setPublicId(String publicId) { this.publicId = publicId; }
}