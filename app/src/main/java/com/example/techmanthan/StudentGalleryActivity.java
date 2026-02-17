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

public class StudentGalleryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private GalleryAdapter adapter;
    private List<GalleryModel> list;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery); // Layout file check kar lena

        recyclerView = findViewById(R.id.galleryRecyclerView);
        progressBar = findViewById(R.id.galleryProgress);

        recyclerView.setLayoutManager(new GridLayoutManager(this, 3));
        list = new ArrayList<>();

        // ✅ FIXED: Context (this), List (list), isAdmin (false)
        adapter = new GalleryAdapter(this, list, false);
        recyclerView.setAdapter(adapter);

        loadData();
    }

    private void loadData() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        FirebaseFirestore.getInstance().collection("gallery").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    list.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        GalleryModel model = doc.toObject(GalleryModel.class);
                        if (model != null) {
                            model.setId(doc.getId()); // Model mein setId hona chahiye
                            list.add(model);
                        }
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}