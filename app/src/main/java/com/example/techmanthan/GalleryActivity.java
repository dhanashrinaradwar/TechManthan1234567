package com.example.techmanthan;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class GalleryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private GalleryAdapter adapter;
    private List<GalleryModel> list;
    private FirebaseFirestore db;
    private ProgressBar progressBar;
    private boolean isAdmin = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        // Agar Admin side se aa rahe ho toh intent me true bhejna
        isAdmin = getIntent().getBooleanExtra("IS_ADMIN", false);

        db = FirebaseFirestore.getInstance();
        progressBar = findViewById(R.id.galleryProgress);
        recyclerView = findViewById(R.id.galleryRecyclerView);

        recyclerView.setLayoutManager(new GridLayoutManager(this, 3)); // 3 Columns
        list = new ArrayList<>();
        adapter = new GalleryAdapter(this, list, isAdmin);
        recyclerView.setAdapter(adapter);

        loadGallery();
    }

    private void loadGallery() {
        progressBar.setVisibility(View.VISIBLE);
        db.collection("gallery").get().addOnSuccessListener(queryDocumentSnapshots -> {
            progressBar.setVisibility(View.GONE);
            list.clear();
            for (DocumentSnapshot doc : queryDocumentSnapshots) {
                GalleryModel model = doc.toObject(GalleryModel.class);
                if (model != null) {
                    model.setDocId(doc.getId());
                    list.add(model);
                }
            }
            adapter.notifyDataSetChanged();
        });
    }
}