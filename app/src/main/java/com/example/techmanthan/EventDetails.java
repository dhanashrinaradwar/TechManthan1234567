package com.example.techmanthan;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

public class EventDetails extends AppCompatActivity {

    public static final String EXTRA_EVENT = "event_extra";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);

        // Setup the toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Show back button

        // Get the Event object from the intent
        Events event = (Events) getIntent().getSerializableExtra(EXTRA_EVENT);

        if (event == null) {
            Toast.makeText(this, "Error: Event data not found.", Toast.LENGTH_LONG).show();
            finish(); // Close the activity if no data
            return;
        }

        // Find UI components
        CollapsingToolbarLayout collapsingToolbarLayout = findViewById(R.id.collapsing_toolbar_layout);
        ImageView eventDetailImageView = findViewById(R.id.eventDetailImageView);
        TextView eventDetailDateTextView = findViewById(R.id.eventDetailDateTextView);
        Chip eventDetailBranchChip = findViewById(R.id.eventDetailBranchChip);
        TextView eventDetailDescriptionTextView = findViewById(R.id.eventDetailDescriptionTextView);
        ExtendedFloatingActionButton registerFab = findViewById(R.id.registerFab);

        // Populate the UI with event data
        collapsingToolbarLayout.setTitle(event.getTitle());
        eventDetailImageView.setImageResource(event.getImageResourceId());
        eventDetailDateTextView.setText(event.getDate());
        eventDetailBranchChip.setText(event.getBranch());
        eventDetailDescriptionTextView.setText(event.getDescription());

        registerFab.setOnClickListener(view -> {
            Toast.makeText(this, "Registration button clicked!", Toast.LENGTH_SHORT).show();
            // TODO: Handle event registration logic
        });
    }

    // Handle the back button click
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
