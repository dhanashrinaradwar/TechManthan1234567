package com.example.techmanthan;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class AdminGalleryActivity extends AppCompatActivity {

    private static final int PICK_FILE = 1;
    private Uri selectedUri;
    private ProgressBar progressBar;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_gallery);

        db = FirebaseFirestore.getInstance();
        progressBar = findViewById(R.id.uploadProgress);

        // Cloudinary setup (Init sirf ek baar hota hai)
        initCloudinary();

        // ✅ IDs updated as per your XML (btnSelectFile & btnUploadFile)
        findViewById(R.id.btnSelectFile).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
            startActivityForResult(intent, PICK_FILE);
        });

        findViewById(R.id.btnUploadFile).setOnClickListener(v -> {
            if (selectedUri != null) {
                uploadToCloudinary(selectedUri);
            } else {
                Toast.makeText(this, "Please select an image or video first", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void initCloudinary() {
        try {
            Map<String, String> config = new HashMap<>();
            config.put("cloud_name", "dzbyd4gih");
            config.put("api_key", "178374752734269");
            config.put("api_secret", "FmoNN68pvS9SFdRvLY2TjSQOf1E");
            MediaManager.init(this, config);
        } catch (Exception e) {
            Log.d("Cloudinary", "Already initialized: " + e.getMessage());
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_FILE && resultCode == RESULT_OK && data != null) {
            selectedUri = data.getData();
            Toast.makeText(this, "File Selected!", Toast.LENGTH_SHORT).show();
        }
    }

    public void uploadToCloudinary(Uri fileUri) {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        // File type check (Image or Video)
        String mimeType = getContentResolver().getType(fileUri);
        String type = (mimeType != null && mimeType.contains("video")) ? "video" : "image";

        MediaManager.get().upload(fileUri)
                .callback(new UploadCallback() {
                    @Override
                    public void onStart(String requestId) {}
                    @Override
                    public void onProgress(String requestId, long bytes, long totalBytes) {}
                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        String url = (String) resultData.get("secure_url");
                        String pId = (String) resultData.get("public_id");
                        saveToFirestore(url, pId, type);
                    }
                    @Override
                    public void onError(String requestId, ErrorInfo error) {
                        if (progressBar != null) progressBar.setVisibility(View.GONE);
                        Toast.makeText(AdminGalleryActivity.this, "Cloudinary Error: " + error.getDescription(), Toast.LENGTH_LONG).show();
                        Log.e("Cloudinary", "Error: " + error.getDescription());
                    }
                    @Override
                    public void onReschedule(String requestId, ErrorInfo error) {}
                }).dispatch();
    }

    private void saveToFirestore(String url, String publicId, String type) {
        Map<String, Object> map = new HashMap<>();
        map.put("url", url);
        map.put("publicId", publicId);
        map.put("type", type);
        map.put("timestamp", System.currentTimeMillis());

        db.collection("gallery").add(map)
                .addOnSuccessListener(documentReference -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Uploaded Successfully!", Toast.LENGTH_SHORT).show();
                    finish(); // Upload ke baad wapas pichle page par
                })
                .addOnFailureListener(e -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Firestore Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}