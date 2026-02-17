package com.example.techmanthan;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import com.google.firebase.firestore.FirebaseFirestore;




import android.view.ViewGroup;
import android.widget.ImageView;
import android.content.Intent;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class GalleryAdapter extends RecyclerView.Adapter<GalleryAdapter.GalleryViewHolder> {

    private Context context;
    private List<GalleryModel> list;
    private boolean isAdmin;

    public GalleryAdapter(Context context, List<GalleryModel> list, boolean isAdmin) {
        this.context = context;
        this.list = list;
        this.isAdmin = isAdmin;
    }

    @NonNull
    @Override
    public GalleryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.gallery_item, parent, false);
        return new GalleryViewHolder(view);
    }



    @Override
    public void onBindViewHolder(@NonNull GalleryViewHolder holder, int position) {
        GalleryModel model = list.get(position);

        if (model == null || model.getUrl() == null) return;

        Glide.with(context).load(model.getUrl()).into(holder.imageView);

        if ("video".equals(model.getType())) {
            holder.playIcon.setVisibility(View.VISIBLE);
        } else {
            holder.playIcon.setVisibility(View.GONE);
        }

        // 🔥 FIX 1: Admin Delete Logic
        // GalleryAdapter.java ke onBindViewHolder ke andar

        if (isAdmin) {
            holder.deleteBtn.setVisibility(View.VISIBLE);
            holder.deleteBtn.setOnClickListener(v -> {
                // Confirm Dialog dikhana hamesha safe rehta hai
                new androidx.appcompat.app.AlertDialog.Builder(context)
                        .setTitle("Delete Photo")
                        .setMessage("Kya aap ye photo gallery se hatana chahte hain?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            deleteFromFirestore(model.getId(), position);
                        })
                        .setNegativeButton("No", null)
                        .show();
            });
        }

        // Full screen view
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, FullscreenImageActivity.class);
            intent.putExtra("url", model.getUrl());
            intent.putExtra("type", model.getType());
            context.startActivity(intent);
        });
    }

    // 🔥 FIX 2: Delete Method
    private void deleteFromFirestore(String docId, int position) {
        if (docId == null || docId.isEmpty()) {
            Toast.makeText(context, "Error: Document ID missing", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseFirestore.getInstance().collection("gallery").document(docId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    list.remove(position);
                    notifyItemRemoved(position);
                    Toast.makeText(context, "Gallery Updated!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public int getItemCount() {
        return (list != null) ? list.size() : 0;
    }

    public static class GalleryViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView, playIcon, deleteBtn;

        public GalleryViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.galleryImage);
            playIcon = itemView.findViewById(R.id.playIcon); // ✅ Ensure XML ID is @id/playIcon
            deleteBtn = itemView.findViewById(R.id.deleteBtn);
        }
    }
}