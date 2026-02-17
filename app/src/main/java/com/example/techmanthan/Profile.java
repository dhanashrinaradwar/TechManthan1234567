package com.example.techmanthan;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class Profile extends AppCompatActivity {

    private TextInputEditText editName, editEmail, editPhone;
    private TextView displayName;
    private Button btnUpdate;
    private ProgressBar loader;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize Views
        editName = findViewById(R.id.editName);
        editEmail = findViewById(R.id.editEmail);
        editPhone = findViewById(R.id.editPhone);
        displayName = findViewById(R.id.displayName);
        btnUpdate = findViewById(R.id.btnUpdate);
        loader = findViewById(R.id.loader);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (mAuth.getCurrentUser() != null) {
            userId = mAuth.getCurrentUser().getUid();
            fetchData();
        }

        btnUpdate.setOnClickListener(v -> updateData());
    }

    private void fetchData() {
        loader.setVisibility(View.VISIBLE);
        db.collection("users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    loader.setVisibility(View.GONE);
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("name");
                        String email = documentSnapshot.getString("email");
                        String phone = documentSnapshot.getString("phone");

                        editName.setText(name);
                        editEmail.setText(email);
                        editPhone.setText(phone);
                        displayName.setText(name);
                    }
                });
    }

    private void updateData() {
        String newName = editName.getText().toString().trim();
        String newPhone = editPhone.getText().toString().trim();

        if (newName.isEmpty() || newPhone.isEmpty()) {
            Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        loader.setVisibility(View.VISIBLE);
        btnUpdate.setEnabled(false);

        // HashMap for partial update
        Map<String, Object> userUpdate = new HashMap<>();
        userUpdate.put("name", newName);
        userUpdate.put("phone", newPhone);

        db.collection("users").document(userId)
                .update(userUpdate)
                .addOnSuccessListener(aVoid -> {
                    loader.setVisibility(View.GONE);
                    btnUpdate.setEnabled(true);
                    displayName.setText(newName);
                    Toast.makeText(this, "Profile Updated Successfully!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    loader.setVisibility(View.GONE);
                    btnUpdate.setEnabled(true);
                    Toast.makeText(this, "Update Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}