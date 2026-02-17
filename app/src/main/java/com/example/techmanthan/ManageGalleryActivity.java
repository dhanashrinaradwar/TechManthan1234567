package com.example.techmanthan;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class ManageGalleryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private GalleryAdapter adapter;
    private List<GalleryModel> list;
    private ProgressBar progressBar;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_gallery);

        db = FirebaseFirestore.getInstance();

        // IDs matching with your activity_manage_gallery.xml
        recyclerView = findViewById(R.id.adminGalleryRecyclerView);
        progressBar = findViewById(R.id.adminProgress);
        View btnAdd = findViewById(R.id.btnGoToUpload);

        if (btnAdd != null) {
            btnAdd.setOnClickListener(v -> {
                Intent intent = new Intent(this, AdminGalleryActivity.class);
                startActivity(intent);
            });
        }

        recyclerView.setLayoutManager(new GridLayoutManager(this, 3));
        list = new ArrayList<>();

        // isAdmin = true for delete button
        adapter = new GalleryAdapter(this, list, true);
        recyclerView.setAdapter(adapter);

        loadData();
    }

    private void loadData() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        db.collection("gallery").addSnapshotListener((value, error) -> {
            if (progressBar != null) progressBar.setVisibility(View.GONE);

            if (error != null) {
                Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                return;
            }

            if (value != null) {
                list.clear();
                for (DocumentSnapshot doc : value.getDocuments()) {
                    GalleryModel model = doc.toObject(GalleryModel.class);
                    if (model != null) {
                        model.setId(doc.getId());
                        list.add(model);
                    }
                }
                adapter.notifyDataSetChanged();
            }
        });
    }

    // Method for Adapter to call
    public void deleteImage(String docId) {
        db.collection("gallery").document(docId).delete()
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show());
    }
}