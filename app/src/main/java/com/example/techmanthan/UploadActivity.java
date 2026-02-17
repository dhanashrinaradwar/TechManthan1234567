package com.example.techmanthan;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONObject;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import okhttp3.*;

public class UploadActivity extends AppCompatActivity {

    private static final int PICK = 101;
    private Uri fileUri;
    private boolean isVideo;

    // 🔴 CHANGE THESE
    private static final String CLOUD = "dzbyd4gih";
    private static final String PRESET = "techmanthan_upload";

    ProgressBar bar;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_upload);

        Button select = findViewById(R.id.btnSelectImage);
        Button upload = findViewById(R.id.btnUploadNow);
        bar = findViewById(R.id.uploadProgress);

        select.setOnClickListener(v -> pick());
        upload.setOnClickListener(v -> {
            if (fileUri != null) uploadFile();
        });
    }

    private void pick() {
        Intent i = new Intent(Intent.ACTION_PICK);
        i.setType("*/*");
        i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*","video/*"});
        startActivityForResult(i, PICK);
    }

    @Override
    protected void onActivityResult(int c, int r, @Nullable Intent d) {
        super.onActivityResult(c, r, d);
        if (c == PICK && r == RESULT_OK && d != null) {
            fileUri = d.getData();
            isVideo = getContentResolver().getType(fileUri).contains("video");
        }
    }

    private void uploadFile() {
        bar.setVisibility(View.VISIBLE);

        try {
            InputStream is = getContentResolver().openInputStream(fileUri);
            byte[] bytes = is.readAllBytes();

            String type = isVideo ? "video" : "image";

            RequestBody body = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("file","file",
                            RequestBody.create(bytes, MediaType.parse("*/*")))
                    .addFormDataPart("upload_preset", PRESET)
                    .build();

            Request req = new Request.Builder()
                    .url("https://api.cloudinary.com/v1_1/"+CLOUD+"/"+type+"/upload")
                    .post(body)
                    .build();

            new OkHttpClient().newCall(req).enqueue(new Callback() {
                @Override public void onFailure(Call c, java.io.IOException e) {}

                @Override public void onResponse(Call c, Response r) {
                    try {
                        String url = new JSONObject(r.body().string())
                                .getString("secure_url");
                        saveToFirestore(url, type);
                    } catch (Exception e) {}
                }
            });

        } catch (Exception e) {}
    }

    private void saveToFirestore(String url, String type) {
        Map<String,Object> m = new HashMap<>();
        m.put("url", url);
        m.put("type", type);
        m.put("timestamp", System.currentTimeMillis());

        FirebaseFirestore.getInstance()
                .collection("gallery")
                .add(m)
                .addOnSuccessListener(d -> runOnUiThread(() -> {
                    bar.setVisibility(View.GONE);
                    finish();
                }));
    }
}
