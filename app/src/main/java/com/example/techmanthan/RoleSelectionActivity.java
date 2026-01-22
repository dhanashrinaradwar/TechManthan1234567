package com.example.techmanthan;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class RoleSelectionActivity extends AppCompatActivity {

    private MaterialCardView studentCard;
    private MaterialCardView coordinatorCard;
    private FirebaseAuth mAuth;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_selection);

        mAuth = FirebaseAuth.getInstance();

        studentCard = findViewById(R.id.studentCard);
        coordinatorCard = findViewById(R.id.coordinatorCard);

        studentCard.setOnClickListener(v -> {
            navigateToLogin("Student");
        });

        coordinatorCard.setOnClickListener(v -> {
            navigateToLogin("Admin");
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Check if user is signed in (non-null) and update UI accordingly.
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if(currentUser != null){
            // If user is already logged in, skip role selection and go to MainActivity
            Intent intent = new Intent(RoleSelectionActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }

    private void navigateToLogin(String role) {
        Intent intent = new Intent(RoleSelectionActivity.this, LoginScreen.class);
        intent.putExtra("USER_ROLE", role); // Pass the role to the login activity
        startActivity(intent);
    }
}

