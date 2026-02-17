package com.example.techmanthan;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.List;

public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {

    private List<VideoModel> list;
    private boolean isAdmin;

    public VideoAdapter(List<VideoModel> list, boolean isAdmin) {
        this.list = list;
        this.isAdmin = isAdmin;
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Ab yahan error nahi aayegi kyunki humne item_video.xml bana di hai
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_video, parent, false);
        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        VideoModel model = list.get(position);
        holder.title.setText(model.getTitle());

        // Admin Access: Delete on Long Press
        if (isAdmin) {
            holder.itemView.setOnLongClickListener(v -> {
                showDeleteDialog(v.getContext(), model.getId(), position);
                return true;
            });
        }

        // On Click: Video play karne ka logic yahan aayega
        holder.itemView.setOnClickListener(v -> {
            // Yahan aap video player activity open kar sakte hain
            Toast.makeText(v.getContext(), "Playing: " + model.getTitle(), Toast.LENGTH_SHORT).show();
        });
    }

    private void showDeleteDialog(Context context, String id, int position) {
        new AlertDialog.Builder(context)
                .setTitle("Delete Video")
                .setMessage("Kya aap is video ko delete karna chahte hain?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    FirebaseFirestore.getInstance().collection("videos").document(id)
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                list.remove(position);
                                notifyItemRemoved(position);
                                Toast.makeText(context, "Video Deleted!", Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class VideoViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        public VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.videoTitle);
        }
    }
}