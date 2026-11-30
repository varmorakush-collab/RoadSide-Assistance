package com.example.roadsideassistance;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class GarageListActivity extends AppCompatActivity {

    private RecyclerView rvGarages;
    private TextView tvEmptyState;
    private ProgressBar progressBar;
    private ChipGroup chipGroupCategory;

    private GarageAdapter adapter;
    private final List<GarageModel> allMechanics = new ArrayList<>();
    private final List<GarageModel> filteredMechanics = new ArrayList<>();
    private String currentCategoryFilter = "all";

    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_garage_list);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mDatabase = FirebaseDatabase.getInstance().getReference();

        rvGarages = findViewById(R.id.rvGarages);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        progressBar = findViewById(R.id.progressBar);
        chipGroupCategory = findViewById(R.id.chipGroupCategory);

        rvGarages.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GarageAdapter(filteredMechanics);
        rvGarages.setAdapter(adapter);

        setupFilters();
        fetchMechanicsFromFirebase();
    }

    private void setupFilters() {
        if (chipGroupCategory != null) {
            chipGroupCategory.setOnCheckedChangeListener((group, checkedId) -> {
                if (checkedId == R.id.chipAll) {
                    currentCategoryFilter = "all";
                } else if (checkedId == R.id.chipEngineBrakes) {
                    currentCategoryFilter = "engine_brakes";
                } else if (checkedId == R.id.chipTowing) {
                    currentCategoryFilter = "towing";
                } else if (checkedId == R.id.chipElectrical) {
                    currentCategoryFilter = "electrical";
                }
                filterMechanics(currentCategoryFilter);
            });
        }
    }

    private void fetchMechanicsFromFirebase() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        if (tvEmptyState != null) tvEmptyState.setVisibility(View.GONE);

        mDatabase.child("mechanics")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (progressBar != null) progressBar.setVisibility(View.GONE);
                        allMechanics.clear();

                        if (snapshot.exists() && snapshot.hasChildren()) {
                            for (DataSnapshot snap : snapshot.getChildren()) {
                                GarageModel model = snap.getValue(GarageModel.class);
                                if (model != null) {
                                    allMechanics.add(model);
                                }
                            }
                        }

                        // If Firebase is empty, load static default mechanics & save to Firebase
                        if (allMechanics.isEmpty()) {
                            loadAndSaveDefaultMechanics();
                        } else {
                            filterMechanics(currentCategoryFilter);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        if (progressBar != null) progressBar.setVisibility(View.GONE);
                        Toast.makeText(GarageListActivity.this, "Failed to load mechanics: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        loadAndSaveDefaultMechanics();
                    }
                });
    }

    private void loadAndSaveDefaultMechanics() {
        allMechanics.clear();

        List<GarageModel> defaultList = new ArrayList<>();
        defaultList.add(new GarageModel(
                "m1",
                "Apex Engine & Brake Specialist",
                "Highway Cross Road, Sector 5, Ahmedabad",
                "1.2 km away",
                "4.9",
                "+919876543210",
                "Engine Overhaul, Brakes & Repairs",
                "AVAILABLE 24/7"
        ));

        defaultList.add(new GarageModel(
                "m2",
                "Metro Express Towing & Mechanical Hub",
                "S.G. Highway, Opp. Commerce Plaza, Ahmedabad",
                "2.8 km away",
                "4.8",
                "+919123456780",
                "Heavy Towing & Emergency Mechanical",
                "AVAILABLE 24/7"
        ));

        defaultList.add(new GarageModel(
                "m3",
                "Citywide Battery & Electrical Repair",
                "Ring Road, Near Service Station, Ahmedabad",
                "4.1 km away",
                "4.7",
                "+919988776655",
                "Battery Jumpstart, Wiring & Electrical",
                "AVAILABLE 24/7"
        ));

        defaultList.add(new GarageModel(
                "m4",
                "National Engine & Clutch Specialist",
                "Vastral Cross Road, Ring Road, Ahmedabad",
                "5.5 km away",
                "5.0",
                "+919554433221",
                "Engine Repair, Clutch & Gearbox",
                "AVAILABLE 24/7"
        ));

        defaultList.add(new GarageModel(
                "m5",
                "Royal Motors & Towing Recovery",
                "Satellite Road, Near Star Mall, Ahmedabad",
                "6.3 km away",
                "4.8",
                "+919887766554",
                "Flatbed Towing & On-Site Repair",
                "AVAILABLE 24/7"
        ));

        allMechanics.addAll(defaultList);

        // Populate node in Firebase so database maintains mechanics
        for (GarageModel mech : defaultList) {
            mDatabase.child("mechanics").child(mech.getId()).setValue(mech);
        }

        filterMechanics(currentCategoryFilter);
    }

    private void filterMechanics(String category) {
        filteredMechanics.clear();

        if ("all".equalsIgnoreCase(category)) {
            filteredMechanics.addAll(allMechanics);
        } else if ("engine_brakes".equalsIgnoreCase(category)) {
            for (GarageModel model : allMechanics) {
                String type = model.getServiceType() != null ? model.getServiceType().toLowerCase() : "";
                if (type.contains("engine") || type.contains("brake") || type.contains("mechanical") || type.contains("repair")) {
                    filteredMechanics.add(model);
                }
            }
        } else if ("towing".equalsIgnoreCase(category)) {
            for (GarageModel model : allMechanics) {
                String type = model.getServiceType() != null ? model.getServiceType().toLowerCase() : "";
                if (type.contains("towing") || type.contains("recovery") || type.contains("flatbed")) {
                    filteredMechanics.add(model);
                }
            }
        } else if ("electrical".equalsIgnoreCase(category)) {
            for (GarageModel model : allMechanics) {
                String type = model.getServiceType() != null ? model.getServiceType().toLowerCase() : "";
                if (type.contains("battery") || type.contains("electrical") || type.contains("wiring")) {
                    filteredMechanics.add(model);
                }
            }
        }

        adapter.notifyDataSetChanged();

        if (filteredMechanics.isEmpty()) {
            if (tvEmptyState != null) {
                tvEmptyState.setVisibility(View.VISIBLE);
                tvEmptyState.setText("No mechanics found in selected category");
            }
        } else {
            if (tvEmptyState != null) {
                tvEmptyState.setVisibility(View.GONE);
            }
        }
    }
}
