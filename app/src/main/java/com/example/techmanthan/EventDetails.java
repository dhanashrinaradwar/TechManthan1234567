package com.example.techmanthan;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class EventDetails extends AppCompatActivity {

    private String docId, eventTitle, eventPrice;
    private boolean isAdmin = false;

    // 🔥 Variable declaration for Receipt and Registration
    private String tempName, tempRoll, tempClass, tempDept;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);

        // 1. Get Data from Intent
        isAdmin = getIntent().getBooleanExtra("isAdmin", false);
        docId = getIntent().getStringExtra("eventDocId");
        eventTitle = getIntent().getStringExtra("eventTitle");
        eventPrice = getIntent().getStringExtra("eventPrice");

        // 2. Bind Views
        TextView tvTitle = findViewById(R.id.eventDetailTitle);
        TextView tvDesc = findViewById(R.id.eventDetailDesc);
        Button btnRegister = findViewById(R.id.btnRegisterEvent);
        Button btnDelete = findViewById(R.id.btnDeleteEvent);

        tvTitle.setText(eventTitle);
        tvDesc.setText(getIntent().getStringExtra("eventDesc"));

        // 3. Visibility Check
        if (isAdmin) {
            btnDelete.setVisibility(View.VISIBLE);
            btnRegister.setVisibility(View.GONE);
        } else {
            btnDelete.setVisibility(View.GONE);
            btnRegister.setVisibility(View.VISIBLE);
        }

        // 4. Register Button Click
        btnRegister.setOnClickListener(v -> showRegistrationForm());

        // 5. Delete Button Click
        btnDelete.setOnClickListener(v -> deleteEvent());
    }

    private void showRegistrationForm() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_registration, null);
        builder.setView(dialogView);

        EditText etName = dialogView.findViewById(R.id.regName);
        EditText etRoll = dialogView.findViewById(R.id.regRoll);
        EditText etClass = dialogView.findViewById(R.id.regClass);
        EditText etDept = dialogView.findViewById(R.id.regDept);
        Button btnPayAndSubmit = dialogView.findViewById(R.id.btnPayAndSubmit);

        AlertDialog dialog = builder.create();

        btnPayAndSubmit.setOnClickListener(v -> {
            tempName = etName.getText().toString().trim();
            tempRoll = etRoll.getText().toString().trim();
            tempClass = etClass.getText().toString().trim();
            tempDept = etDept.getText().toString().trim();

            if (tempName.isEmpty() || tempRoll.isEmpty()) {
                Toast.makeText(this, "Please fill Name and Roll Number", Toast.LENGTH_SHORT).show();
            } else {
                dialog.dismiss(); // Close form
                startUpiPayment(); // Call payment
            }
        });

        dialog.show();
    }

    private void startUpiPayment() {
        String upiId = "8421139684@fam"; // APNI UPI ID
        String payeeName = "TechManthan Admin";
        String transactionNote = "Registration for " + eventTitle;

        Uri uri = Uri.parse("upi://pay").buildUpon()
                .appendQueryParameter("pa", upiId)
                .appendQueryParameter("pn", payeeName)
                .appendQueryParameter("tn", transactionNote)
                .appendQueryParameter("am", eventPrice)
                .appendQueryParameter("cu", "INR")
                .build();

        Intent upiPayIntent = new Intent(Intent.ACTION_VIEW);
        upiPayIntent.setData(uri);

        Intent chooser = Intent.createChooser(upiPayIntent, "Pay with");
        if (null != chooser.resolveActivity(getPackageManager())) {
            startActivityForResult(chooser, 1001);
        } else {
            Toast.makeText(this, "No UPI app found!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1001) {
            // Firestore mein data save karein
            saveRegistrationToFirestore();
            // Receipt dikhayein
            showReceiptDialog();
        }
    }

    private void saveRegistrationToFirestore() {
        Map<String, Object> reg = new HashMap<>();
        reg.put("studentName", tempName);
        reg.put("rollNo", tempRoll);
        reg.put("className", tempClass);
        reg.put("department", tempDept);
        reg.put("eventTitle", eventTitle);
        reg.put("status", "Paid (Pending Verification)");

        FirebaseFirestore.getInstance().collection("registrations").add(reg)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Registration Data Saved!", Toast.LENGTH_SHORT).show();
                });
    }

    private void showReceiptDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View receiptView = getLayoutInflater().inflate(R.layout.dialog_receipt, null);
        builder.setView(receiptView);

        TextView rName = receiptView.findViewById(R.id.receiptName);
        TextView rEvent = receiptView.findViewById(R.id.receiptEvent);
        TextView rAmount = receiptView.findViewById(R.id.receiptAmount);
        TextView rId = receiptView.findViewById(R.id.receiptId);

        String transactionId = "TXN" + System.currentTimeMillis();

        rName.setText("Student: " + tempName);
        rEvent.setText("Event: " + eventTitle);
        rAmount.setText("Paid: ₹" + eventPrice);
        rId.setText("Ref ID: " + transactionId);

        builder.setPositiveButton("Close", (d, w) -> d.dismiss());
        builder.setCancelable(false);
        builder.show();
    }

    private void deleteEvent() {
        if (docId != null) {
            FirebaseFirestore.getInstance().collection("events").document(docId).delete()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Event Deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    });
        }
    }
}