package com.example.techmanthan;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class ViewRegistrationsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RegistrationAdapter adapter;
    private List<RegistrationModel> registrationList;
    private FirebaseFirestore db;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_registrations);

        db = FirebaseFirestore.getInstance();
        progressBar = findViewById(R.id.regProgressBar);
        recyclerView = findViewById(R.id.regRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        registrationList = new ArrayList<>();
        // Note: Aapko RegistrationAdapter aur RegistrationModel bhi banana padega niche dekhein
        adapter = new RegistrationAdapter(registrationList);
        recyclerView.setAdapter(adapter);

        fetchRegistrations();
    }

    private void fetchRegistrations() {
        progressBar.setVisibility(View.VISIBLE);
        db.collection("registrations").get()
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        registrationList.clear();
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            RegistrationModel model = doc.toObject(RegistrationModel.class);
                            registrationList.add(model);
                        }
                        adapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(this, "Error fetching data", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}