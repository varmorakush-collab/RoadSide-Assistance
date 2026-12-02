package com.example.roadsideassistance;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class GarageListActivity extends AppCompatActivity implements GarageAdapter.OnMechanicActionListener {

    private RecyclerView rvGarages;
    private TextView tvEmptyState;
    private ProgressBar progressBar;
    private ChipGroup chipGroupCategory;

    private GarageAdapter adapter;
    private final List<GarageModel> allMechanics = new ArrayList<>();
    private final List<GarageModel> filteredMechanics = new ArrayList<>();
    private final Set<String> favoriteMechanicIds = new HashSet<>();
    private String currentCategoryFilter = "all";

    private DatabaseReference mDatabase;

    // Passed Intent Extras from Vehicle Issue Form
    private String passedVehicleType;
    private String passedIssueCategory;
    private String passedIssueDesc;
    private String passedLocation;
    private String passedRequestTable = "battery_requests";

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

        // Read Passed Extras
        if (getIntent() != null) {
            passedVehicleType = getIntent().getStringExtra("vehicleType");
            passedIssueCategory = getIntent().getStringExtra("issueCategory");
            passedIssueDesc = getIntent().getStringExtra("issueDesc");
            passedLocation = getIntent().getStringExtra("location");
            String reqTable = getIntent().getStringExtra("requestTable");
            if (reqTable != null && !reqTable.isEmpty()) {
                passedRequestTable = reqTable;
            }
        }

        rvGarages = findViewById(R.id.rvGarages);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        progressBar = findViewById(R.id.progressBar);
        chipGroupCategory = findViewById(R.id.chipGroupCategory);

        rvGarages.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GarageAdapter(filteredMechanics, this);
        rvGarages.setAdapter(adapter);

        setupFilters();

        if (passedIssueCategory != null) {
            String catLower = passedIssueCategory.toLowerCase();
            if (catLower.contains("engine") || catLower.contains("brake")) {
                currentCategoryFilter = "engine_brakes";
                if (chipGroupCategory != null) chipGroupCategory.check(R.id.chipEngineBrakes);
            } else if (catLower.contains("towing") || catLower.contains("tyre") || catLower.contains("flat")) {
                currentCategoryFilter = "towing";
                if (chipGroupCategory != null) chipGroupCategory.check(R.id.chipTowing);
            } else if (catLower.contains("battery") || catLower.contains("electrical")) {
                currentCategoryFilter = "electrical";
                if (chipGroupCategory != null) chipGroupCategory.check(R.id.chipElectrical);
            }
        }

        fetchFavoriteMechanics();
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

    private void fetchFavoriteMechanics() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;

        mDatabase.child("favorite_mechanics").child(currentUser.getUid())
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        favoriteMechanicIds.clear();
                        if (snapshot.exists()) {
                            for (DataSnapshot snap : snapshot.getChildren()) {
                                favoriteMechanicIds.add(snap.getKey());
                            }
                        }
                        if (adapter != null) {
                            adapter.setFavoriteIds(favoriteMechanicIds);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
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

        defaultList.add(new GarageModel(
                "m6",
                "Speedy Tyre Puncture & Mobile Service",
                "Ring Road Bypass, Near Toll Plaza, Ahmedabad",
                "1.8 km away",
                "4.9",
                "+919776655443",
                "Tyre Puncture Repair, Stepney Change & Wheel Balancing",
                "AVAILABLE 24/7"
        ));

        allMechanics.addAll(defaultList);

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
                if (type.contains("towing") || type.contains("recovery") || type.contains("flatbed") || type.contains("tyre") || type.contains("puncture")) {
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

    @Override
    public void onMechanicClick(GarageModel mechanic, int position) {
        showMechanicProfileDialog(mechanic);
    }

    @Override
    public void onToggleFavorite(GarageModel mechanic, int position, boolean isFavorite) {
        if (mechanic == null || mechanic.getId() == null) return;

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please log in to save favorites", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = currentUser.getUid();
        DatabaseReference favRef = mDatabase.child("favorite_mechanics").child(userId).child(mechanic.getId());

        if (isFavorite) {
            favRef.setValue(mechanic)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(GarageListActivity.this, "Saved " + mechanic.getName() + " to Favorites! ❤️", Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            favRef.removeValue()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(GarageListActivity.this, "Removed " + mechanic.getName() + " from Favorites", Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    private void showMechanicProfileDialog(GarageModel mechanic) {
        if (mechanic == null) return;

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_mechanic_profile, null);

        TextView tvProfileMechanicName = dialogView.findViewById(R.id.tvProfileMechanicName);
        TextView tvProfileRating = dialogView.findViewById(R.id.tvProfileRating);
        TextView tvProfileAvailability = dialogView.findViewById(R.id.tvProfileAvailability);
        TextView tvProfileSpecialty = dialogView.findViewById(R.id.tvProfileSpecialty);
        TextView tvProfileExperience = dialogView.findViewById(R.id.tvProfileExperience);
        TextView tvProfileAddress = dialogView.findViewById(R.id.tvProfileAddress);
        TextView tvProfileDistance = dialogView.findViewById(R.id.tvProfileDistance);

        ImageButton ibProfileFavorite = dialogView.findViewById(R.id.ibProfileFavorite);
        MaterialButton btnProfileCallMechanic = dialogView.findViewById(R.id.btnProfileCallMechanic);
        MaterialButton btnProfileSendRequest = dialogView.findViewById(R.id.btnProfileSendRequest);
        TextView tvProfileClose = dialogView.findViewById(R.id.tvProfileClose);

        if (tvProfileMechanicName != null) tvProfileMechanicName.setText(mechanic.getName() != null ? mechanic.getName() : "N/A");
        if (tvProfileRating != null) tvProfileRating.setText(mechanic.getRating() != null ? mechanic.getRating() + " ★" : "4.9 ★");
        if (tvProfileAvailability != null) tvProfileAvailability.setText(mechanic.getAvailabilityStatus() != null ? mechanic.getAvailabilityStatus() : "AVAILABLE 24/7");
        if (tvProfileSpecialty != null) tvProfileSpecialty.setText(mechanic.getServiceType() != null ? mechanic.getServiceType() : "General Repairs & Towing");
        if (tvProfileAddress != null) tvProfileAddress.setText("Address: " + (mechanic.getAddress() != null ? mechanic.getAddress() : "N/A"));
        if (tvProfileDistance != null) tvProfileDistance.setText("Distance: " + (mechanic.getDistance() != null ? mechanic.getDistance() : "N/A"));

        if (ibProfileFavorite != null) {
            boolean isFav = mechanic.getId() != null && favoriteMechanicIds.contains(mechanic.getId());
            ibProfileFavorite.setImageResource(isFav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);

            ibProfileFavorite.setOnClickListener(v -> {
                boolean newFavState = !favoriteMechanicIds.contains(mechanic.getId());
                if (newFavState) {
                    favoriteMechanicIds.add(mechanic.getId());
                    ibProfileFavorite.setImageResource(R.drawable.ic_heart_filled);
                } else {
                    favoriteMechanicIds.remove(mechanic.getId());
                    ibProfileFavorite.setImageResource(R.drawable.ic_heart_outline);
                }
                adapter.setFavoriteIds(favoriteMechanicIds);
                onToggleFavorite(mechanic, -1, newFavState);
            });
        }

        AlertDialog profileDialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(true)
                .create();

        if (btnProfileCallMechanic != null) {
            btnProfileCallMechanic.setOnClickListener(v -> {
                profileDialog.dismiss();
                onCallMechanic(mechanic, -1);
            });
        }

        if (btnProfileSendRequest != null) {
            btnProfileSendRequest.setOnClickListener(v -> {
                profileDialog.dismiss();
                onRequestMechanic(mechanic, -1);
            });
        }

        MaterialButton btnProfileRateMechanic = dialogView.findViewById(R.id.btnProfileRateMechanic);
        if (btnProfileRateMechanic != null) {
            btnProfileRateMechanic.setOnClickListener(v -> {
                profileDialog.dismiss();
                Intent intent = new Intent(this, FeedbackActivity.class);
                intent.putExtra("mechanicId", mechanic.getId());
                intent.putExtra("mechanicName", mechanic.getName());
                startActivity(intent);
            });
        }

        if (tvProfileClose != null) {
            tvProfileClose.setOnClickListener(v -> profileDialog.dismiss());
        }

        profileDialog.show();
    }

    @Override
    public void onRequestMechanic(GarageModel mechanic, int position) {
        if (mechanic == null) return;
        saveContactedMechanic(mechanic);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please log in to send a request", Toast.LENGTH_SHORT).show();
            return;
        }

        String vType = passedVehicleType != null ? passedVehicleType : "Car";
        String cat = passedIssueCategory != null ? passedIssueCategory : "General Issue";
        String desc = passedIssueDesc != null ? passedIssueDesc : "Roadside breakdown assistance";
        String loc = passedLocation != null ? passedLocation : "Current location";

        String userId = currentUser.getUid();
        String userEmail = currentUser.getEmail() != null ? currentUser.getEmail() : "Unknown";
        String requestId = mDatabase.child(passedRequestTable).push().getKey();

        if (requestId == null) {
            requestId = "mech_" + System.currentTimeMillis();
        }

        String fullIssueString = "[" + cat + "] " + desc;
        String assignedTechnician = mechanic.getName() + " (" + mechanic.getServiceType() + " - Ph: " + mechanic.getPhone() + ")";

        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("requestId", requestId);
        requestMap.put("userId", userId);
        requestMap.put("userEmail", userEmail);
        requestMap.put("vehicleType", vType);
        requestMap.put("issue", fullIssueString);
        requestMap.put("location", loc);
        requestMap.put("status", "pending");
        requestMap.put("assignedTechnician", assignedTechnician);
        requestMap.put("createdAt", System.currentTimeMillis());

        mDatabase.child(passedRequestTable).child(requestId).setValue(requestMap)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        new AlertDialog.Builder(GarageListActivity.this)
                                .setTitle("Request Sent to " + mechanic.getName())
                                .setMessage("Your breakdown details and location have been sent successfully to " + mechanic.getName() + " (" + mechanic.getPhone() + ")!")
                                .setIcon(R.drawable.ic_check_circle)
                                .setCancelable(false)
                                .setPositiveButton("OK", (dialog, which) -> {
                                    Intent intent = new Intent(GarageListActivity.this, MainActivity.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                    finish();
                                })
                                .show();
                    } else {
                        Toast.makeText(GarageListActivity.this, "Failed to send request. Try again.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onCallMechanic(GarageModel mechanic, int position) {
        if (mechanic != null) {
            saveContactedMechanic(mechanic);
            if (mechanic.getPhone() != null && !mechanic.getPhone().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + mechanic.getPhone()));
                startActivity(intent);
            }
        }
    }

    private void saveContactedMechanic(GarageModel mechanic) {
        if (mechanic == null || mechanic.getId() == null) return;
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;
        String userId = currentUser.getUid();
        mDatabase.child("contacted_mechanics").child(userId).child(mechanic.getId()).setValue(mechanic);
    }
}
