package com.example.techmanthan;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager; // Added for events
import androidx.recyclerview.widget.RecyclerView; // Keep only one import

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements
        NavigationView.OnNavigationItemSelectedListener,
        BranchAdapter.OnBranchClickListener {

    private DrawerLayout drawerLayout;
    private RecyclerView branchesRecyclerView;
    private RecyclerView eventsRecyclerView; // Aligned with your intent
    private ProgressBar progressBar;
    private BranchAdapter branchAdapter;
    private List<Branch> branchList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        progressBar = findViewById(R.id.progressBar);

        // --- NAV HEADER DATA LOADING ---
        View headerView = navigationView.getHeaderView(0);
        TextView navUserName = headerView.findViewById(R.id.nav_user_name);
        TextView navUserEmail = headerView.findViewById(R.id.nav_user_email);

        if (mAuth.getCurrentUser() != null) {
            String userId = mAuth.getCurrentUser().getUid();
            db.collection("users").document(userId).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            navUserName.setText(documentSnapshot.getString("name"));
                            navUserEmail.setText(documentSnapshot.getString("email"));
                        }
                    });
        }

        // --- BRANCH RECYCLERVIEW (GRID LAYOUT) ---
        branchesRecyclerView = findViewById(R.id.branchesRecyclerView);
        branchList = new ArrayList<>();
        branchAdapter = new BranchAdapter(branchList, this);

        branchesRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        branchesRecyclerView.setAdapter(branchAdapter);

        // --- EVENTS RECYCLERVIEW SETUP (Optional but safe) ---
        eventsRecyclerView = findViewById(R.id.eventsRecyclerView);
        if (eventsRecyclerView != null) {
            eventsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        }

        setupFullDepartmentList();

        // ✅ Only Load the Latest Upcoming Event
        loadLatestEvent();
    }

    private void setupFullDepartmentList() {
        branchList.clear();
        branchList.add(new Branch("CIVIL ENGG", R.drawable.civil_logo));
        branchList.add(new Branch("COMPUTER ENGG", R.drawable.computer_logo));
        branchList.add(new Branch("ELECTRONICS", R.drawable.electrical_logo));
        branchList.add(new Branch("INFO. TECH.", R.drawable.it_logo));
        branchList.add(new Branch("MECHANICAL", R.drawable.mech_logo));
        branchList.add(new Branch("ROBOTICS", R.drawable.auto_logo));
        branchAdapter.notifyDataSetChanged();
    }

    private void loadLatestEvent() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        db.collection("events")
                .orderBy("date", Query.Direction.ASCENDING)
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);

                    if (!queryDocumentSnapshots.isEmpty()) {
                        DocumentSnapshot doc = queryDocumentSnapshots.getDocuments().get(0);
                        EventModel event = doc.toObject(EventModel.class);
                        if (event != null) {
                            event.setDocId(doc.getId());
                            setupLatestEventBanner(event);
                        }
                    } else {
                        View banner = findViewById(R.id.nearbyEventBanner);
                        if (banner != null) banner.setVisibility(View.GONE);
                    }
                })
                .addOnFailureListener(e -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    Log.e("FirestoreError", "Error: " + e.getMessage());
                });
    }

    private void setupLatestEventBanner(EventModel latestEvent) {
        MaterialCardView banner = findViewById(R.id.nearbyEventBanner);
        TextView bannerText = findViewById(R.id.bannerText);

        if (banner != null && latestEvent != null) {
            banner.setVisibility(View.VISIBLE);
            bannerText.setText("Featured: " + latestEvent.getTitle() + "\nDate: " + latestEvent.getDate());

            banner.setOnClickListener(v -> {
                Intent intent = new Intent(this, RegistrationActivity.class);
                intent.putExtra("EVENT_NAME", latestEvent.getTitle());
                intent.putExtra("EVENT_FEE", latestEvent.getPrice());
                startActivity(intent);
            });
        }
    }

    @Override
    public void onBranchClick(Branch branch) {
        Intent intent = new Intent(this, BranchEventsActivity.class);
        intent.putExtra("BRANCH_NAME", branch.getName());
        startActivity(intent);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_gallery) {
            startActivity(new Intent(this, GalleractivityActivity.class));
        } else if (id == R.id.nav_contact) {
            startActivity(new Intent(this, ContactUsActivity.class));
        } else if (id == R.id.nav_events) {
            startActivity(new Intent(this, EventsActivity.class));
        } else if (id == R.id.nav_profile) {
            startActivity(new Intent(this, Profile.class));
        } else if (id == R.id.nav_logout) {
            mAuth.signOut();
            Intent intent = new Intent(MainActivity.this, RoleSelectionActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            Toast.makeText(this, "Logged Out", Toast.LENGTH_SHORT).show();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}