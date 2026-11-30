package com.example.roadsideassistance;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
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
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RequestVehicleIssueActivity extends AppCompatActivity {

    private TextInputLayout tilVehicleType;
    private TextInputLayout tilIssueCategory;
    private TextInputLayout tilIssueDescription;
    private TextInputLayout tilLocation;

    private AutoCompleteTextView actvVehicleType;
    private AutoCompleteTextView actvIssueCategory;
    private TextInputEditText etIssueDescription;
    private TextInputEditText etLocation;

    private RecyclerView rvMatchingMechanics;
    private TextView tvNoMechanicsFound;
    private MaterialButton btnSubmitIssueRequest;
    private ProgressBar progressBar;
    private TextView tvBackToMain;

    private SelectMechanicAdapter mechanicAdapter;
    private final List<GarageModel> allMechanics = new ArrayList<>();
    private final List<GarageModel> matchingMechanics = new ArrayList<>();
    private GarageModel selectedMechanic = null;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_request_vehicle_issue);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        initViews();
        setupDropdowns();
        setupTextWatchers();
        setupMechanicsList();

        fetchMechanicsFromFirebase();

        btnSubmitIssueRequest.setOnClickListener(v -> handleSubmitRequest());
        tvBackToMain.setOnClickListener(v -> finish());
    }

    private void initViews() {
        tilVehicleType = findViewById(R.id.tilVehicleType);
        tilIssueCategory = findViewById(R.id.tilIssueCategory);
        tilIssueDescription = findViewById(R.id.tilIssueDescription);
        tilLocation = findViewById(R.id.tilLocation);

        actvVehicleType = findViewById(R.id.actvVehicleType);
        actvIssueCategory = findViewById(R.id.actvIssueCategory);
        etIssueDescription = findViewById(R.id.etIssueDescription);
        etLocation = findViewById(R.id.etLocation);

        rvMatchingMechanics = findViewById(R.id.rvMatchingMechanics);
        tvNoMechanicsFound = findViewById(R.id.tvNoMechanicsFound);
        btnSubmitIssueRequest = findViewById(R.id.btnSubmitIssueRequest);
        progressBar = findViewById(R.id.progressBar);
        tvBackToMain = findViewById(R.id.tvBackToMain);
    }

    private void setupDropdowns() {
        String[] vehicleTypes = getResources().getStringArray(R.array.vehicle_types);
        ArrayAdapter<String> vehicleAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, vehicleTypes);
        actvVehicleType.setAdapter(vehicleAdapter);

        String[] issueCategories = getResources().getStringArray(R.array.issue_categories);
        ArrayAdapter<String> issueAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, issueCategories);
        actvIssueCategory.setAdapter(issueAdapter);

        actvIssueCategory.setOnItemClickListener((parent, view, position, id) -> {
            String selectedCategory = (String) parent.getItemAtPosition(position);
            filterMechanicsByIssueCategory(selectedCategory);
        });
    }

    private void setupTextWatchers() {
        TextWatcher clearErrorWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tilVehicleType.setError(null);
                tilIssueCategory.setError(null);
                tilIssueDescription.setError(null);
                tilLocation.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        actvVehicleType.addTextChangedListener(clearErrorWatcher);
        actvIssueCategory.addTextChangedListener(clearErrorWatcher);
        etIssueDescription.addTextChangedListener(clearErrorWatcher);
        etLocation.addTextChangedListener(clearErrorWatcher);
    }

    private void setupMechanicsList() {
        rvMatchingMechanics.setLayoutManager(new LinearLayoutManager(this));
        mechanicAdapter = new SelectMechanicAdapter(matchingMechanics, mechanic -> selectedMechanic = mechanic);
        rvMatchingMechanics.setAdapter(mechanicAdapter);
    }

    private void fetchMechanicsFromFirebase() {
        mDatabase.child("mechanics")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        allMechanics.clear();
                        if (snapshot.exists()) {
                            for (DataSnapshot snap : snapshot.getChildren()) {
                                GarageModel model = snap.getValue(GarageModel.class);
                                if (model != null) {
                                    allMechanics.add(model);
                                }
                            }
                        }

                        if (allMechanics.isEmpty()) {
                            populateDefaultMechanics();
                        } else {
                            filterMechanicsByIssueCategory(actvIssueCategory.getText() != null ? actvIssueCategory.getText().toString() : "");
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        populateDefaultMechanics();
                    }
                });
    }

    private void populateDefaultMechanics() {
        allMechanics.clear();

        allMechanics.add(new GarageModel(
                "m1",
                "Apex Engine & Brake Specialist",
                "Highway Cross Road, Sector 5, Ahmedabad",
                "1.2 km away",
                "4.9",
                "+919876543210",
                "Engine Overhaul, Brakes & Repairs",
                "AVAILABLE 24/7"
        ));

        allMechanics.add(new GarageModel(
                "m2",
                "Metro Express Towing & Mechanical Hub",
                "S.G. Highway, Opp. Commerce Plaza, Ahmedabad",
                "2.8 km away",
                "4.8",
                "+919123456780",
                "Heavy Towing & Emergency Mechanical",
                "AVAILABLE 24/7"
        ));

        allMechanics.add(new GarageModel(
                "m3",
                "Citywide Battery & Electrical Repair",
                "Ring Road, Near Service Station, Ahmedabad",
                "4.1 km away",
                "4.7",
                "+919988776655",
                "Battery Jumpstart, Wiring & Electrical",
                "AVAILABLE 24/7"
        ));

        allMechanics.add(new GarageModel(
                "m4",
                "National Engine & Clutch Specialist",
                "Vastral Cross Road, Ring Road, Ahmedabad",
                "5.5 km away",
                "5.0",
                "+919554433221",
                "Engine Repair, Clutch & Gearbox",
                "AVAILABLE 24/7"
        ));

        allMechanics.add(new GarageModel(
                "m5",
                "Royal Motors & Towing Recovery",
                "Satellite Road, Near Star Mall, Ahmedabad",
                "6.3 km away",
                "4.8",
                "+919887766554",
                "Flatbed Towing & On-Site Repair",
                "AVAILABLE 24/7"
        ));

        filterMechanicsByIssueCategory(actvIssueCategory.getText() != null ? actvIssueCategory.getText().toString() : "");
    }

    private void filterMechanicsByIssueCategory(String category) {
        matchingMechanics.clear();
        String catLower = category.toLowerCase();

        if (TextUtils.isEmpty(category) || catLower.contains("other")) {
            matchingMechanics.addAll(allMechanics);
        } else {
            for (GarageModel mech : allMechanics) {
                String service = mech.getServiceType() != null ? mech.getServiceType().toLowerCase() : "";
                if (catLower.contains("engine") && (service.contains("engine") || service.contains("mechanical"))) {
                    matchingMechanics.add(mech);
                } else if (catLower.contains("brake") && (service.contains("brake") || service.contains("repair"))) {
                    matchingMechanics.add(mech);
                } else if (catLower.contains("battery") && (service.contains("battery") || service.contains("electrical"))) {
                    matchingMechanics.add(mech);
                } else if (catLower.contains("tyre") && (service.contains("repair") || service.contains("towing"))) {
                    matchingMechanics.add(mech);
                } else if (catLower.contains("clutch") && (service.contains("engine") || service.contains("clutch") || service.contains("gearbox"))) {
                    matchingMechanics.add(mech);
                } else if (service.contains("repair") || service.contains("mechanical")) {
                    matchingMechanics.add(mech);
                }
            }
            if (matchingMechanics.isEmpty()) {
                matchingMechanics.addAll(allMechanics);
            }
        }

        if (!matchingMechanics.isEmpty()) {
            selectedMechanic = matchingMechanics.get(0);
        } else {
            selectedMechanic = null;
        }

        mechanicAdapter = new SelectMechanicAdapter(matchingMechanics, mechanic -> selectedMechanic = mechanic);
        rvMatchingMechanics.setAdapter(mechanicAdapter);

        if (matchingMechanics.isEmpty()) {
            tvNoMechanicsFound.setVisibility(View.VISIBLE);
            rvMatchingMechanics.setVisibility(View.GONE);
        } else {
            tvNoMechanicsFound.setVisibility(View.GONE);
            rvMatchingMechanics.setVisibility(View.VISIBLE);
        }
    }

    private void handleSubmitRequest() {
        String vehicleType = actvVehicleType.getText() != null ? actvVehicleType.getText().toString().trim() : "";
        String issueCategory = actvIssueCategory.getText() != null ? actvIssueCategory.getText().toString().trim() : "";
        String issueDesc = etIssueDescription.getText() != null ? etIssueDescription.getText().toString().trim() : "";
        String location = etLocation.getText() != null ? etLocation.getText().toString().trim() : "";

        tilVehicleType.setError(null);
        tilIssueCategory.setError(null);
        tilIssueDescription.setError(null);
        tilLocation.setError(null);

        boolean isValid = true;
        View focusView = null;

        if (TextUtils.isEmpty(vehicleType)) {
            tilVehicleType.setError("Please select a vehicle type");
            focusView = actvVehicleType;
            isValid = false;
        }

        if (TextUtils.isEmpty(issueCategory)) {
            tilIssueCategory.setError("Please select an issue category");
            if (focusView == null) focusView = actvIssueCategory;
            isValid = false;
        }

        if (TextUtils.isEmpty(issueDesc)) {
            tilIssueDescription.setError("Please describe the specific issue");
            if (focusView == null) focusView = etIssueDescription;
            isValid = false;
        }

        if (TextUtils.isEmpty(location)) {
            tilLocation.setError("Current location is required");
            if (focusView == null) focusView = etLocation;
            isValid = false;
        }

        if (selectedMechanic == null) {
            Toast.makeText(this, "Please select a mechanic from the list below", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isValid) {
            if (focusView != null) {
                focusView.requestFocus();
            }
            return;
        }

        storeRequestInFirebase(vehicleType, issueCategory, issueDesc, location, selectedMechanic);
    }

    private void storeRequestInFirebase(String vehicleType, String issueCategory, String issueDesc, String location, GarageModel mechanic) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            showErrorPopup("Authentication Required", "Please log in again to submit an issue request.");
            return;
        }

        showLoading(true);

        String userId = currentUser.getUid();
        String userEmail = currentUser.getEmail() != null ? currentUser.getEmail() : "Unknown";
        String requestId = mDatabase.child("battery_requests").push().getKey();

        if (requestId == null) {
            requestId = "mech_" + System.currentTimeMillis();
        }

        String fullIssueString = "[" + issueCategory + "] " + issueDesc;
        String assignedTechnician = mechanic.getName() + " (" + mechanic.getServiceType() + " - Ph: " + mechanic.getPhone() + ")";

        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("requestId", requestId);
        requestMap.put("userId", userId);
        requestMap.put("userEmail", userEmail);
        requestMap.put("vehicleType", vehicleType);
        requestMap.put("issue", fullIssueString);
        requestMap.put("location", location);
        requestMap.put("status", "pending");
        requestMap.put("assignedTechnician", assignedTechnician);
        requestMap.put("createdAt", System.currentTimeMillis());

        mDatabase.child("battery_requests").child(requestId).setValue(requestMap)
                .addOnCompleteListener(task -> {
                    showLoading(false);
                    if (task.isSuccessful()) {
                        showSuccessPopup(mechanic);
                    } else {
                        Exception e = task.getException();
                        String msg = e != null ? e.getMessage() : "Failed to store request.";
                        showErrorPopup("Storage Failed", msg);
                    }
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    showErrorPopup("Storage Failed", "Error: " + e.getMessage());
                });
    }

    private void showSuccessPopup(GarageModel mechanic) {
        new AlertDialog.Builder(this)
                .setTitle("Request Sent to " + mechanic.getName())
                .setMessage("Your breakdown details and location have been sent successfully to " + mechanic.getName() + " (" + mechanic.getPhone() + ")!")
                .setIcon(R.drawable.ic_check_circle)
                .setCancelable(false)
                .setPositiveButton("OK", (dialog, which) -> {
                    Intent intent = new Intent(RequestVehicleIssueActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .show();
    }

    private void showErrorPopup(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            btnSubmitIssueRequest.setEnabled(false);
            btnSubmitIssueRequest.setAlpha(0.6f);
        } else {
            progressBar.setVisibility(View.GONE);
            btnSubmitIssueRequest.setEnabled(true);
            btnSubmitIssueRequest.setAlpha(1.0f);
        }
    }
}
