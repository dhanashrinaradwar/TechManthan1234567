package com.example.techmanthan;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class AdminDashboardActivity extends AppCompatActivity {

    private Button addEventButton, viewEventsButton, btnManageGallery, adminLogoutButton;
    private MaterialButton btnviewStudents; // MaterialButton sahi hai

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // 1. Saare IDs ko connect karein (Yahan miss ho raha tha)
        addEventButton = findViewById(R.id.addEventButton);
        viewEventsButton = findViewById(R.id.viewEventsButton);
        btnManageGallery = findViewById(R.id.btnManageGallery);
        adminLogoutButton = findViewById(R.id.adminLogoutButton);
        btnviewStudents = findViewById(R.id.btnviewStudents); // ✅ YE LINE ZAROORI HAI

        // 2. Add Event Button Logic
        addEventButton.setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboardActivity.this, AddEventActivity.class));
        });

        // 3. View All Events Logic
        viewEventsButton.setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboardActivity.this, AdminViewEventsActivity.class));
        });

        // 4. Manage Gallery Logic
        btnManageGallery.setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboardActivity.this, ManageGalleryActivity.class));
        });

        // 5. Logout Logic
        adminLogoutButton.setOnClickListener(v -> {
            Toast.makeText(this, "Logged Out", Toast.LENGTH_SHORT).show();
            finish();
        });

        // 6. View Registered Students Logic
        if (btnviewStudents != null) {
            btnviewStudents.setOnClickListener(v -> {
                // Check karein ki aapki activity ka naam "ViewStudentsActivity" hai ya "viewStudentsActivity"
                startActivity(new Intent(AdminDashboardActivity.this,
                        viewStudentsActivity.class));
            });
        }
    }
}