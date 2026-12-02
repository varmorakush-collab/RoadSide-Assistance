package com.example.roadsideassistance;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RequestFlatTireActivity extends AppCompatActivity {

    private TextInputLayout tilVehicleType;
    private TextInputLayout tilIssueDescription;
    private TextInputLayout tilLocation;

    private AutoCompleteTextView actvVehicleType;
    private TextInputEditText etIssueDescription;
    private TextInputEditText etLocation;

    private MaterialButton btnFindMechanics;
    private TextView tvBackToMain;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_request_flat_tire);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupDropdowns();
        setupTextWatchers();

        btnFindMechanics.setOnClickListener(v -> handleFindMechanics());
        tvBackToMain.setOnClickListener(v -> finish());
    }

    private void initViews() {
        tilVehicleType = findViewById(R.id.tilVehicleType);
        tilIssueDescription = findViewById(R.id.tilIssueDescription);
        tilLocation = findViewById(R.id.tilLocation);

        actvVehicleType = findViewById(R.id.actvVehicleType);
        etIssueDescription = findViewById(R.id.etIssueDescription);
        etLocation = findViewById(R.id.etLocation);

        btnFindMechanics = findViewById(R.id.btnFindMechanics);
        tvBackToMain = findViewById(R.id.tvBackToMain);
    }

    private void setupDropdowns() {
        String[] vehicleTypes = getResources().getStringArray(R.array.vehicle_types);
        ArrayAdapter<String> vehicleAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, vehicleTypes);
        actvVehicleType.setAdapter(vehicleAdapter);
    }

    private void setupTextWatchers() {
        TextWatcher clearErrorWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tilVehicleType.setError(null);
                tilIssueDescription.setError(null);
                tilLocation.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        actvVehicleType.addTextChangedListener(clearErrorWatcher);
        etIssueDescription.addTextChangedListener(clearErrorWatcher);
        etLocation.addTextChangedListener(clearErrorWatcher);
    }

    private void handleFindMechanics() {
        String vehicleType = actvVehicleType.getText() != null ? actvVehicleType.getText().toString().trim() : "";
        String issueDesc = etIssueDescription.getText() != null ? etIssueDescription.getText().toString().trim() : "";
        String location = etLocation.getText() != null ? etLocation.getText().toString().trim() : "";

        tilVehicleType.setError(null);
        tilIssueDescription.setError(null);
        tilLocation.setError(null);

        View focusView = null;

        if (TextUtils.isEmpty(vehicleType)) {
            tilVehicleType.setError("Please select a vehicle type");
            focusView = actvVehicleType;
            if (focusView != null) {
                focusView.requestFocus();
            }
            return;
        }

        if (TextUtils.isEmpty(issueDesc)) {
            tilIssueDescription.setError("Please describe the flat tire issue");
            focusView = etIssueDescription;
            if (focusView != null) {
                focusView.requestFocus();
            }
            return;
        }

        if (TextUtils.isEmpty(location)) {
            tilLocation.setError("Current breakdown location is required");
            focusView = etLocation;
            if (focusView != null) {
                focusView.requestFocus();
            }
            return;
        }

        // Navigate to GarageListActivity with Intent Extras for Task 2 & Task 3 (storing in flat_tire_requests)
        Intent intent = new Intent(RequestFlatTireActivity.this, GarageListActivity.class);
        intent.putExtra("vehicleType", vehicleType);
        intent.putExtra("issueCategory", "Towing");
        intent.putExtra("issueDesc", issueDesc);
        intent.putExtra("location", location);
        intent.putExtra("requestTable", "flat_tire_requests");
        startActivity(intent);
    }
}
