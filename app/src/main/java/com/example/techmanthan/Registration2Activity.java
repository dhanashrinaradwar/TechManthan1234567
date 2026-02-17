package com.example.techmanthan;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class Registration2Activity extends AppCompatActivity {

    private Button btnPayNow, btnVerify;
    private LinearLayout layoutVerification;
    private EditText etUTR;
    private ProgressBar progressBar;
    private FirebaseFirestore db;
    private String eventName, eventPrice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration2);

        db = FirebaseFirestore.getInstance();
        eventName = getIntent().getStringExtra("EVENT_NAME");
        eventPrice = getIntent().getStringExtra("EVENT_FEE");

        btnPayNow = findViewById(R.id.btnPayNow);
        btnVerify = findViewById(R.id.btnVerifyAndSubmit);
        layoutVerification = findViewById(R.id.layoutVerification);
        etUTR = findViewById(R.id.etUTR);
        progressBar = findViewById(R.id.loadingBar);

        btnPayNow.setOnClickListener(v -> startUpiIntent());
        btnVerify.setOnClickListener(v -> verifyUTR());
    }

    private void startUpiIntent() {
        String upiId = "dhanshri.n@ptyes"; // 👈 CHANGE THIS TO YOUR UPI
        Uri uri = Uri.parse("upi://pay").buildUpon()
                .appendQueryParameter("pa", upiId)
                .appendQueryParameter("pn", "JSP Event")
                .appendQueryParameter("tn", "Reg: " + eventName)
                .appendQueryParameter("am", eventPrice)
                .appendQueryParameter("cu", "INR").build();

        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(uri);
        startActivityForResult(Intent.createChooser(intent, "Pay with"), 123);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 123) {
            layoutVerification.setVisibility(View.VISIBLE);
            btnPayNow.setVisibility(View.GONE);
            Toast.makeText(this, "Payment initiated. Now enter UTR to confirm.", Toast.LENGTH_LONG).show();
        }
    }

    private void verifyUTR() {
        String utr = etUTR.getText().toString().trim();
        if (utr.length() != 12) {
            Toast.makeText(this, "Enter 12-digit UTR", Toast.LENGTH_SHORT).show();
            return;
        }
        progressBar.setVisibility(View.VISIBLE);
        db.collection("registrations").whereEqualTo("utr_id", utr).get()
                .addOnSuccessListener(snapshots -> {
                    if (snapshots.isEmpty()) { saveToFirebase(utr); }
                    else {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(this, "UTR already used!", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void saveToFirebase(String utr) {
        Map<String, Object> reg = new HashMap<>();
        reg.put("utr_id", utr);
        reg.put("event_name", eventName);
        reg.put("user_id", FirebaseAuth.getInstance().getUid());
        reg.put("status", "Confirmed");

        db.collection("registrations").add(reg).addOnSuccessListener(doc -> {
            progressBar.setVisibility(View.GONE);
            Intent intent = new Intent(this, ReceiptActivity.class);
            intent.putExtra("TXN_ID", utr);
            intent.putExtra("E_NAME", eventName);
            startActivity(intent);
            finish();
        });
    }
}