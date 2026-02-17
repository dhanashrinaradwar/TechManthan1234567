package com.example.techmanthan;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.MediaController;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.widget.VideoView;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.github.chrisbanes.photoview.PhotoView;

public class FullscreenImageActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_full_screen_image);

        PhotoView photoView = findViewById(R.id.photo_view);
        VideoView videoView = findViewById(R.id.video_view);
        ProgressBar progressBar = findViewById(R.id.fullProgress);

        String url = getIntent().getStringExtra("url");
        String type = getIntent().getStringExtra("type");

        // Debugging ke liye Toast
        if (url == null) {
            Toast.makeText(this, "Error: URL missing!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if ("video".equals(type)) {
            photoView.setVisibility(View.GONE);
            videoView.setVisibility(View.VISIBLE);

            videoView.setVideoPath(url);
            MediaController mc = new MediaController(this);
            mc.setAnchorView(videoView);
            videoView.setMediaController(mc);

            videoView.setOnPreparedListener(mp -> {
                progressBar.setVisibility(View.GONE);
                videoView.start();
            });
        } else {
            videoView.setVisibility(View.GONE);
            photoView.setVisibility(View.VISIBLE);

            Glide.with(this).load(url).into(photoView);
            progressBar.setVisibility(View.GONE);
            // PhotoView pinch-zoom apne aap handle karta hai
        }
    }
}