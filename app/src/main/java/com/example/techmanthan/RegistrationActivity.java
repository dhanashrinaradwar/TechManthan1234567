package com.example.techmanthan;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class RegistrationActivity extends AppCompatActivity {

    private TextInputEditText etName, etClass, etDept, etRollNo;
    private Button btnPay;
    private String eventName, eventFee;
    private FirebaseFirestore db;

    // Yahan apni REAL UPI ID daalein (Jisme paise chahiye)
    private final String UPI_ID = "8421139684@fam";
    private final String MERCHANT_NAME = "JSP Events";
    private final int UPI_PAYMENT_REQUEST_CODE = 123;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        db = FirebaseFirestore.getInstance();

        // Bind Views
        etName = findViewById(R.id.etStudentName);
        etClass = findViewById(R.id.etStudentClass);
        etDept = findViewById(R.id.etStudentDept);
        etRollNo = findViewById(R.id.etStudentRoll);
        btnPay = findViewById(R.id.btnPayAndRegister);

        // Receive Data
        eventName = getIntent().getStringExtra("EVENT_NAME");
        eventFee = getIntent().getStringExtra("EVENT_FEE");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Register: " + eventName);
        }

        btnPay.setOnClickListener(v -> {
            if (validateInputs()) {
                payUsingUPI();
            }
        });
    }

    private boolean validateInputs() {
        if (etName.getText().toString().trim().isEmpty() ||
                etRollNo.getText().toString().trim().isEmpty() ||
                etClass.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Please fill all details", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void payUsingUPI() {
        // UPI Deep Link taiyar karna
        Uri uri = Uri.parse("upi://pay").buildUpon()
                .appendQueryParameter("pa", UPI_ID)      // Payer Address
                .appendQueryParameter("pn", MERCHANT_NAME) // Payer Name
                .appendQueryParameter("tn", "Reg: " + eventName) // Transaction Note
                .appendQueryParameter("am", eventFee)    // Amount
                .appendQueryParameter("cu", "INR")       // Currency
                .build();

        Intent upiPayIntent = new Intent(Intent.ACTION_VIEW);
        upiPayIntent.setData(uri);

        // Apps dikhane ke liye chooser
        Intent chooser = Intent.createChooser(upiPayIntent, "Pay with any UPI App");

        if (null != chooser.resolveActivity(getPackageManager())) {
            startActivityForResult(chooser, UPI_PAYMENT_REQUEST_CODE);
        } else {
            Toast.makeText(this, "No UPI app found on this device!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == UPI_PAYMENT_REQUEST_CODE) {
            // UPI app se wapas aane par status check karein
            if (data != null) {
                String response = data.getStringExtra("response");
                checkPaymentStatus(response);
            } else {
                Toast.makeText(this, "Payment cancelled by user.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void checkPaymentStatus(String response) {
        // Response format: txnId=...&responseCode=00&Status=SUCCESS&txnRef=...
        if (response != null && (response.toLowerCase().contains("success") || response.contains("00"))) {
            saveDataToFirestore("UPI_TXN_" + System.currentTimeMillis());
        } else {
            Toast.makeText(this, "Payment Failed or Cancelled", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveDataToFirestore(String txnId) {
        Map<String, Object> regData = new HashMap<>();
        regData.put("studentName", etName.getText().toString().trim());
        regData.put("rollNo", etRollNo.getText().toString().trim());
        regData.put("department", etDept.getText().toString().trim());
        regData.put("class", etClass.getText().toString().trim());
        regData.put("eventName", eventName);
        regData.put("txnId", txnId);
        regData.put("status", "Confirmed");

        db.collection("Registrations").add(regData)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Registration Successful!", Toast.LENGTH_LONG).show();

                    Intent intent = new Intent(this, ReceiptActivity.class);
                    intent.putExtra("PAY_ID", txnId);
                    intent.putExtra("EVENT", eventName);
                    intent.putExtra("NAME", etName.getText().toString());
                    intent.putExtra("FEE", eventFee);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error saving data", Toast.LENGTH_SHORT).show());
    }
}