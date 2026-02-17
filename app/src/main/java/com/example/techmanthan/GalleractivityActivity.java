package com.example.techmanthan;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.List;

public class GalleractivityActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private GalleryAdapter adapter;
    private List<GalleryModel> galleryList;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        // ProgressBar setup (taki user ko pata chale data load ho raha hai)
        progressBar = findViewById(R.id.galleryProgress);

        recyclerView = findViewById(R.id.galleryRecyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2)); // 2 columns

        galleryList = new ArrayList<>();

        // ✅ FIXED: Yahan 3 parameters bheje hain (Context, List, isAdmin)
        // Agar aap Student side se hain toh 'false' pass karein
        adapter = new GalleryAdapter(this, galleryList, false);
        recyclerView.setAdapter(adapter);

        fetchGalleryPhotos();
    }

    private void fetchGalleryPhotos() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        FirebaseFirestore.getInstance().collection("gallery")
                // .orderBy("timestamp", Query.Direction.DESCENDING) // Agar timestamp hai toh use karein
                .addSnapshotListener((value, error) -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);

                    if (error != null) {
                        Log.e("FirestoreError", error.getMessage());
                        return;
                    }

                    if (value != null) {
                        galleryList.clear();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            GalleryModel model = doc.toObject(GalleryModel.class);
                            if (model != null) {
                                // Model mein docId set karein taaki admin use delete kar sake
                                model.setDocId(doc.getId());
                                galleryList.add(model);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }
}