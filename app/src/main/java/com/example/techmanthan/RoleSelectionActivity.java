package com.example.techmanthan;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;

public class RoleSelectionActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_selection);

        mAuth = FirebaseAuth.getInstance();

        MaterialCardView studentCard = findViewById(R.id.studentCard);
        MaterialCardView coordinatorCard = findViewById(R.id.coordinatorCard);

        // --- STUDENT LOGIC ---
        studentCard.setOnClickListener(v -> {
            // Check karein ki user pehle se logged in hai ya nahi
            if (mAuth.getCurrentUser() != null) {
                // Agar logged in hai, toh seedha Home (MainActivity) par bhejo
                startActivity(new Intent(RoleSelectionActivity.this, MainActivity.class));
            } else {
                // Agar logged in nahi hai, toh pehle LoginScreen dikhao
                startActivity(new Intent(RoleSelectionActivity.this, LoginScreen.class));
            }
        });

        // --- COORDINATOR / ADMIN LOGIC ---
        coordinatorCard.setOnClickListener(v -> {
            showAdminLoginDialog();
        });
    }

    private void showAdminLoginDialog() {
        final EditText passwordInput = new EditText(this);
        passwordInput.setHint("Enter Admin Password");
        passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        // Dialog ko padding dene ke liye (UI behtar lagta hai)
        passwordInput.setPadding(50, 40, 50, 40);

        new AlertDialog.Builder(this)
                .setTitle("Admin Access")
                .setMessage("Please enter the secret password to continue:")
                .setView(passwordInput)
                .setPositiveButton("Login", (dialog, which) -> {
                    String pass = passwordInput.getText().toString();
                    if (pass.equals("admin123")) {
                        startActivity(new Intent(RoleSelectionActivity.this, AdminDashboardActivity.class));
                    } else {
                        Toast.makeText(this, "Wrong Password!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}