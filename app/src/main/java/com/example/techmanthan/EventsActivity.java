package com.example.techmanthan;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.List;

public class EventsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private EventAdapter adapter;
    private List<EventModel> eventList;
    private FirebaseFirestore db;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Step 1: Layout Set Karein
        setContentView(R.layout.activity_events);

        // Step 2: Views Initialize Karein
        db = FirebaseFirestore.getInstance();
        progressBar = findViewById(R.id.progressBarEvents);
        recyclerView = findViewById(R.id.eventsRecyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        eventList = new ArrayList<>();

        // Student mode ke liye simple constructor
        adapter = new EventAdapter(eventList);
        recyclerView.setAdapter(adapter);

        // Step 3: Data Load Karein
        loadEvents();
    }

    private void loadEvents() {
        progressBar.setVisibility(View.VISIBLE);

        // "events" collection se data uthana (Make sure spelling is small 'e')
        db.collection("events")
                .orderBy("date", Query.Direction.ASCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    progressBar.setVisibility(View.GONE);
                    eventList.clear();

                    if (queryDocumentSnapshots.isEmpty()) {
                        Toast.makeText(this, "No events found!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        // Debugging Log: Logcat mein check karne ke liye
                        Log.d("FIRESTORE_DATA", "Aaya: " + doc.getData());

                        EventModel event = doc.toObject(EventModel.class);
                        if (event != null) {
                            event.setDocId(doc.getId());
                            eventList.add(event);
                        }
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Log.e("FirestoreError", e.getMessage());
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}