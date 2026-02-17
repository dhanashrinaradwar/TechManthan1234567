package com.example.techmanthan;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

public class ConatctUsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_us);

        // Naye XML ki IDs use kar rahe hain
        MaterialCardView cardCall = findViewById(R.id.cardCall);
        MaterialCardView cardEmail = findViewById(R.id.cardEmail);

        // College Number par Call karne ke liye
        cardCall.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:+917558476133"));
            startActivity(intent);
        });

        // Principal ko Email karne ke liye
        cardEmail.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:principal@jspmjspoly.edu.in"));
            intent.putExtra(Intent.EXTRA_SUBJECT, "Query from TechManthan App");
            startActivity(Intent.createChooser(intent, "Send Email"));
        });
    }
}