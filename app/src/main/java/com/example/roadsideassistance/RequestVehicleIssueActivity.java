package com.example.roadsideassistance;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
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

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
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

    private MaterialButton btnSubmitIssueRequest;
    private ProgressBar progressBar;
    private TextView tvBackToMain;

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
            tilIssueCategory.setError("Please select an issue category (Engine, Brakes, etc.)");
            if (focusView == null) focusView = actvIssueCategory;
            isValid = false;
        }

        if (TextUtils.isEmpty(issueDesc)) {
            tilIssueDescription.setError("Please describe the specific issue");
            if (focusView == null) focusView = etIssueDescription;
            isValid = false;
        } else if (issueDesc.length() < 3) {
            tilIssueDescription.setError("Issue description is too short");
            if (focusView == null) focusView = etIssueDescription;
            isValid = false;
        }

        if (TextUtils.isEmpty(location)) {
            tilLocation.setError("Current breakdown location is required");
            if (focusView == null) focusView = etLocation;
            isValid = false;
        } else if (location.length() < 3) {
            tilLocation.setError("Location address is too short");
            if (focusView == null) focusView = etLocation;
            isValid = false;
        }

        if (!isValid) {
            if (focusView != null) {
                focusView.requestFocus();
            }
            return;
        }

        storeRequestInFirebase(vehicleType, issueCategory, issueDesc, location);
    }

    private void storeRequestInFirebase(String vehicleType, String issueCategory, String issueDesc, String location) {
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

        String[] dummySpecialists = {
                "Apex Auto Garage (Engine & Brakes Specialist - 4.9★ - Ph: +91 9876543210)",
                "Metro Repair Hub (Transmission & Mechanical Tech - 4.8★ - Ph: +91 9123456780)",
                "Citywide Roadside Service (Senior Mechanic - 4.9★ - Ph: +91 9988776655)",
                "National Highway Service Station (Master Repair Tech - 5.0★ - Ph: +91 9554433221)"
        };
        int randomIndex = (int) (Math.random() * dummySpecialists.length);
        String assignedTechnician = dummySpecialists[randomIndex];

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
                        showSuccessPopup(issueCategory);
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

    private void showSuccessPopup(String issueCategory) {
        new AlertDialog.Builder(this)
                .setTitle("Vehicle Issue Reported")
                .setMessage("Your " + issueCategory + " request has been submitted successfully! A specialist mechanic has been assigned.")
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
