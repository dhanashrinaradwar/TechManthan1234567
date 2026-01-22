package com.example.techmanthan;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Use a Handler to delay the transition to the next activity
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Check if a user is already logged in
            // For now, we'll go to the role selection.
            // In the future, you could check Firebase Auth here and go straight to MainActivity.
            Intent intent = new Intent(SplashActivity.this, RoleSelectionActivity.class);
            startActivity(intent);

            // Finish the SplashActivity so the user can't go back to it
            finish();
        }, SPLASH_DELAY);
    }
}

