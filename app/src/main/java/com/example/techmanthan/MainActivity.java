package com.example.techmanthan;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MainActivity extends AppCompatActivity implements BranchAdapter.OnBranchClickListener, NavigationView.OnNavigationItemSelectedListener {

    private static final String TAG = "MainActivity";

    // UI Components
    private DrawerLayout drawerLayout;
    private Toolbar toolbar;
    private NavigationView navigationView;
    private RecyclerView branchesRecyclerView;
    private RecyclerView eventsRecyclerView;
    private ProgressBar progressBar;

    // Adapters and Lists
    private BranchAdapter branchAdapter;
    private EventAdapter eventAdapter;
    private List<Branch> branchList;
    private List<Events> eventList;

    // Firebase
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Initialize UI
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        progressBar = findViewById(R.id.progressBar);

        // Setup Drawer
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Setup RecyclerViews
        setupBranchesRecyclerView();
        setupEventsRecyclerView();

        // Update Nav Header
        updateNavHeader();

        // Initially load all events
        loadEvents("All");
    }

    private void setupBranchesRecyclerView() {
        branchesRecyclerView = findViewById(R.id.branchesRecyclerView);
        branchesRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        branchList = new ArrayList<>();
        branchList.add(new Branch("All", R.drawable.mech));
        branchList.add(new Branch("Computer", R.drawable.cobranch));
        branchList.add(new Branch("IT", R.drawable.cobranch));
        branchList.add(new Branch("Civil", R.drawable.civil));
        branchList.add(new Branch("Mechanical", R.drawable.mech));
        branchList.add(new Branch("Electrical", R.drawable.entc));

        branchAdapter = new BranchAdapter(branchList, this);
        branchesRecyclerView.setAdapter(branchAdapter);
    }

    private void setupEventsRecyclerView() {
        eventsRecyclerView = findViewById(R.id.eventsRecyclerView);
        eventsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        eventList = new ArrayList<>();
        eventAdapter = new EventAdapter(eventList);
        eventsRecyclerView.setAdapter(eventAdapter);
    }

    private void loadEvents(String branchName) {
        progressBar.setVisibility(View.VISIBLE);
        eventList.clear();

        Query query;
        if (branchName.equalsIgnoreCase("All")) {
            query = db.collection("events").orderBy("date", Query.Direction.DESCENDING);
        } else {
            query = db.collection("events")
                    .whereEqualTo("branch", branchName)
                    .orderBy("date", Query.Direction.DESCENDING);
        }

        query.get().addOnCompleteListener(task -> {
            progressBar.setVisibility(View.GONE);
            if (task.isSuccessful()) {
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Events event = document.toObject(Events.class);
                    eventList.add(event);
                }
                eventAdapter.notifyDataSetChanged();
                if (eventList.isEmpty()) {
                    Toast.makeText(this, "No events found for " + branchName, Toast.LENGTH_SHORT).show();
                }
            } else {
                Log.w(TAG, "Error getting documents.", Objects.requireNonNull(task.getException()));
                Toast.makeText(MainActivity.this, "Failed to load events.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateNavHeader() {
        View headerView = navigationView.getHeaderView(0);
        TextView navUserName = headerView.findViewById(R.id.nav_header_name);
        TextView navUserEmail = headerView.findViewById(R.id.nav_header_email);

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            navUserEmail.setText(currentUser.getEmail());
            // You might want to fetch the user's name from your database and set it here
            navUserName.setText("Student");
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_profile) {
            startActivity(new Intent(MainActivity.this, Profile.class));
        } else if (id == R.id.nav_logout) {
            mAuth.signOut();
            Intent intent = new Intent(MainActivity.this, LoginScreen.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }
        // Add other navigation items here (e.g., Gallery, Contact Us)

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBranchClick(Branch branch) {
        loadEvents(branch.getName());
        Toast.makeText(this, "Showing events for " + branch.getName(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}

