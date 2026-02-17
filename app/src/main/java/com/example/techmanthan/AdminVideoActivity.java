package com.example.techmanthan;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class AdminVideoActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private VideoAdapter adapter;
    private List<VideoModel> list;
    private Button btnAddVideo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_video); // Ise Step 2 mein banayenge

        recyclerView = findViewById(R.id.recyclerViewAdminVideo);
        btnAddVideo = findViewById(R.id.btnAddVideo);

        list = new ArrayList<>();
        // isAdmin = true taaki delete button dikhe
        adapter = new VideoAdapter(list, true);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        fetchVideos();

        btnAddVideo.setOnClickListener(v -> {
            // Naya video add karne ke liye screen
            startActivity(new Intent(this, UploadActivity.class));
        });
    }

    private void fetchVideos() {
        FirebaseFirestore.getInstance().collection("videos")
                .addSnapshotListener((value, error) -> {
                    if (value != null) {
                        list.clear();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            VideoModel model = doc.toObject(VideoModel.class);
                            if (model != null) {
                                model.setId(doc.getId());
                                list.add(model);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }
}