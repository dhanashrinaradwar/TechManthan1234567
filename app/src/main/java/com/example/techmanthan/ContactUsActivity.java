package com.example.techmanthan;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

public class ContactUsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_us);

        MaterialCardView cardCall = findViewById(R.id.cardCall);
        MaterialCardView cardEmail = findViewById(R.id.cardEmail);

        // Click to call
        cardCall.setOnClickListener(v -> {
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:+917558476133"));
            startActivity(callIntent);
        });

        // Click to email
        cardEmail.setOnClickListener(v -> {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:principal@jspmjspoly.edu.in"));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Query from TechManthan App");
            startActivity(Intent.createChooser(emailIntent, "Send Email"));
        });
    }
}