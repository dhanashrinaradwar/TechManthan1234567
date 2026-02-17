package com.example.techmanthan;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class GalleryFragment extends Fragment {

    private RecyclerView recyclerView;
    private GalleryAdapter adapter;
    private List<GalleryModel> galleryList;
    private ProgressBar loader;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Step 1: Ensure correct layout name
        View view = inflater.inflate(R.layout.fragment_gallery, container, false);

        try {
            // Step 2: Initialize views safely
            recyclerView = view.findViewById(R.id.recyclerViewGallery);
            loader = view.findViewById(R.id.galleryLoader);
            db = FirebaseFirestore.getInstance();

            galleryList = new ArrayList<>();
            // ✅ Sahi Tareeka (Fragment ke liye)
            adapter = new GalleryAdapter(getContext(), galleryList, false);

            if (recyclerView != null) {
                recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
                recyclerView.setAdapter(adapter);
            }

            fetchGalleryImages();

        } catch (Exception e) {
            Log.e("CRASH_ERROR", "Error in onCreateView: " + e.getMessage());
        }

        return view;
    }

    private void fetchGalleryImages() {
        if (loader != null) loader.setVisibility(View.VISIBLE);

        db.collection("gallery").addSnapshotListener((value, error) -> {
            if (loader != null) loader.setVisibility(View.GONE);

            if (error != null) {
                Log.e("FIRESTORE_ERROR", error.getMessage());
                return;
            }

            if (value != null) {
                galleryList.clear();
                for (DocumentSnapshot doc : value.getDocuments()) {
                    GalleryModel model = doc.toObject(GalleryModel.class);
                    if (model != null) {
                        model.setId(doc.getId());
                        galleryList.add(model);
                    }
                }
                adapter.notifyDataSetChanged();
            }
        });
    }
}