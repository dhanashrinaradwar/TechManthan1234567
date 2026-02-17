package com.example.techmanthan;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import com.example.techmanthan.EventModel;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class AdminViewEventsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private EventAdapter adapter;
    private List<EventModel> eventList;
    private FirebaseFirestore db;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_view_events);

        db = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.adminEventsRecyclerView);
        progressBar = findViewById(R.id.adminProgressBar);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        eventList = new ArrayList<>();

        // Admin mode setup: Pass List, isAdmin=true, and the Listener
        adapter = new EventAdapter(eventList, true, new EventAdapter.OnEventDeleteListener() {
            @Override
            public void onDeleteClick(int position) {
                deleteEvent(position);
            }
        });

        recyclerView.setAdapter(adapter);
        loadEventsFromFirestore();
    }

    private void loadEventsFromFirestore() {
        progressBar.setVisibility(View.VISIBLE);

        // FIX: Collection name changed to "events" (small e) to match your Firestore
        db.collection("events").get().addOnSuccessListener(queryDocumentSnapshots -> {
            eventList.clear();
            for (DocumentSnapshot doc : queryDocumentSnapshots) {
                EventModel event = doc.toObject(EventModel.class);
                if (event != null) {
                    // CRUCIAL: Save document ID to model for Edit/Delete
                    event.setDocId(doc.getId());
                    eventList.add(event);
                }
            }
            adapter.notifyDataSetChanged();
            progressBar.setVisibility(View.GONE);
        }).addOnFailureListener(e -> {
            progressBar.setVisibility(View.GONE);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void deleteEvent(int position) {
        EventModel event = eventList.get(position);
        String docId = event.getDocId();

        if (docId == null) {
            Toast.makeText(this, "Error: Document ID not found", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("events").document(docId).delete()
                .addOnSuccessListener(aVoid -> {
                    eventList.remove(position);
                    adapter.notifyItemRemoved(position);
                    Toast.makeText(this, "Event Deleted from all places", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Delete Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}