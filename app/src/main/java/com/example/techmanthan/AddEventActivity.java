package com.example.techmanthan;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class AddEventActivity extends AppCompatActivity {

    private TextInputEditText etTitle, etBranch, etDate, etPrice, etDesc;
    private Button btnPublish;
    private FirebaseFirestore db;

    private boolean isEditMode = false;
    private String docId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_event);

        db = FirebaseFirestore.getInstance();

        etTitle = findViewById(R.id.etEventTitle);
        etBranch = findViewById(R.id.etEventBranch);
        etDate = findViewById(R.id.etEventDate);
        etPrice = findViewById(R.id.etEventPrice);
        etDesc = findViewById(R.id.etEventDesc);
        btnPublish = findViewById(R.id.btnPublishEvent);

        if (getIntent().hasExtra("IS_EDIT")) {
            isEditMode = true;
            docId = getIntent().getStringExtra("DOC_ID");

            etTitle.setText(getIntent().getStringExtra("TITLE"));
            etBranch.setText(getIntent().getStringExtra("BRANCH"));
            etDate.setText(getIntent().getStringExtra("DATE"));
            etPrice.setText(getIntent().getStringExtra("PRICE"));
            etDesc.setText(getIntent().getStringExtra("DESC"));

            btnPublish.setText("Update Event");
        }

        btnPublish.setOnClickListener(v -> saveEventToFirebase());
    }

    private void saveEventToFirebase() {
        String title = etTitle.getText().toString().trim();
        // Zaroori: Branch name hamesha Uppercase mein save karein
        String branch = etBranch.getText().toString().trim().toUpperCase();
        String date = etDate.getText().toString().trim();
        String price = etPrice.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();

        if (title.isEmpty() || branch.isEmpty() || price.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields!", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> event = new HashMap<>();
        event.put("title", title);
        event.put("branch", branch);
        event.put("date", date);
        event.put("price", price);
        event.put("description", desc);

        if (isEditMode) {
            db.collection("events").document(docId).set(event)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Event Updated Successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> showErrorDialog(e.getMessage()));
        } else {
            db.collection("events").add(event)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this, "Event Added Successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> showErrorDialog(e.getMessage()));
        }
    }

    private void showErrorDialog(String error) {
        new AlertDialog.Builder(this)
                .setTitle("Operation Failed")
                .setMessage(error)
                .setPositiveButton("OK", null)
                .show();
    }
}