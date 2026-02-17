package com.example.techmanthan;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Ensure karein ki ye layout file aapke 'res/layout' folder mein hai
        setContentView(R.layout.activity_profile);
    }
}