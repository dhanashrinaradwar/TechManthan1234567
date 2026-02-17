package com.example.techmanthan;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;

public class ReceiptActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receipt);

        String txnId = getIntent().getStringExtra("TXN_ID");
        String eventName = getIntent().getStringExtra("E_NAME");

        TextView tvInfo = findViewById(R.id.tvReceiptInfo);
        ImageView ivQR = findViewById(R.id.ivTicketQR);

        tvInfo.setText("Event: " + eventName + "\nTransaction ID: " + txnId);

        try {
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.encodeBitmap(txnId, BarcodeFormat.QR_CODE, 500, 500);
            ivQR.setImageBitmap(bitmap);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}