package com.example.techmanthan;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class BranchEventsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private EventAdapter adapter;
    private List<EventModel> eventList;
    private FirebaseFirestore db;
    private ProgressBar progressBar;
    private String branchName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_branch_events);

        db = FirebaseFirestore.getInstance();

        // Get branch name and convert to Uppercase for perfect matching
        branchName = getIntent().getStringExtra("BRANCH_NAME");
        if (branchName != null) {
            branchName = branchName.trim().toUpperCase();
        }

        if (getSupportActionBar() != null && branchName != null) {
            getSupportActionBar().setTitle(branchName);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerView = findViewById(R.id.branchEventsRecyclerView);
        progressBar = findViewById(R.id.branchProgressBar);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        eventList = new ArrayList<>();
        adapter = new EventAdapter(eventList);
        recyclerView.setAdapter(adapter);

        loadBranchSpecificEvents();
    }

    private void loadBranchSpecificEvents() {
        if (branchName == null) {
            Toast.makeText(this, "Branch not found", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        // Firestore Query with filtering
        db.collection("events")
                .whereEqualTo("branch", branchName)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    eventList.clear();
                    if (queryDocumentSnapshots.isEmpty()) {
                        Toast.makeText(this, "No events found for " + branchName, Toast.LENGTH_LONG).show();
                    } else {
                        for (DocumentSnapshot doc : queryDocumentSnapshots) {
                            EventModel event = doc.toObject(EventModel.class);
                            if (event != null) {
                                event.setDocId(doc.getId());
                                eventList.add(event);
                            }
                        }
                    }
                    adapter.notifyDataSetChanged();
                    progressBar.setVisibility(View.GONE);
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}