package com.example.roadsideassistance;

import android.os.Bundle;
import android.text.TextUtils;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class VehicleManagerActivity extends AppCompatActivity implements VehicleAdapter.OnVehicleActionListener {

    private RecyclerView rvVehicles;
    private TextView tvEmptyState;
    private ProgressBar progressBar;
    private ExtendedFloatingActionButton fabAddVehicle;

    private VehicleAdapter adapter;
    private final List<VehicleModel> vehicleList = new ArrayList<>();
    private DatabaseReference mDatabase;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_vehicle_manager);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userId = user.getUid();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        rvVehicles = findViewById(R.id.rvVehicles);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        progressBar = findViewById(R.id.progressBar);
        fabAddVehicle = findViewById(R.id.fabAddVehicle);

        rvVehicles.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VehicleAdapter(vehicleList, this);
        rvVehicles.setAdapter(adapter);

        fabAddVehicle.setOnClickListener(v -> showAddVehicleDialog());

        loadUserVehicles();
    }

    private void loadUserVehicles() {
        progressBar.setVisibility(View.VISIBLE);

        mDatabase.child("vehicles")
                .orderByChild("userId")
                .equalTo(userId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        progressBar.setVisibility(View.GONE);
                        vehicleList.clear();

                        if (snapshot.exists()) {
                            for (DataSnapshot snap : snapshot.getChildren()) {
                                VehicleModel vehicle = snap.getValue(VehicleModel.class);
                                if (vehicle != null) {
                                    vehicleList.add(vehicle);
                                }
                            }
                        }

                        adapter.notifyDataSetChanged();

                        if (vehicleList.isEmpty()) {
                            tvEmptyState.setVisibility(View.VISIBLE);
                        } else {
                            tvEmptyState.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(VehicleManagerActivity.this, "Failed to load vehicles", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showAddVehicleDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_vehicle, null);
        TextInputEditText etVehicleModel = dialogView.findViewById(R.id.etVehicleModel);
        TextInputEditText etVehicleNumber = dialogView.findViewById(R.id.etVehicleNumber);
        AutoCompleteTextView actvVehicleType = dialogView.findViewById(R.id.actvVehicleType);

        String[] vehicleTypes = getResources().getStringArray(R.array.vehicle_types);
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, vehicleTypes);
        actvVehicleType.setAdapter(typeAdapter);

        new AlertDialog.Builder(this)
                .setTitle("Add New Vehicle")
                .setView(dialogView)
                .setPositiveButton("Add", (dialog, which) -> {
                    String model = etVehicleModel.getText() != null ? etVehicleModel.getText().toString().trim() : "";
                    String number = etVehicleNumber.getText() != null ? etVehicleNumber.getText().toString().trim() : "";
                    String type = actvVehicleType.getText() != null ? actvVehicleType.getText().toString().trim() : "";

                    if (TextUtils.isEmpty(model) || TextUtils.isEmpty(number) || TextUtils.isEmpty(type)) {
                        Toast.makeText(VehicleManagerActivity.this, "All fields are required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    boolean isFirst = vehicleList.isEmpty();
                    String vehicleId = mDatabase.child("vehicles").push().getKey();
                    if (vehicleId == null) {
                        vehicleId = "v_" + System.currentTimeMillis();
                    }

                    VehicleModel vehicle = new VehicleModel(vehicleId, userId, model, number, type, isFirst);

                    mDatabase.child("vehicles").child(vehicleId).setValue(vehicle)
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    Toast.makeText(VehicleManagerActivity.this, "Vehicle added successfully!", Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(VehicleManagerActivity.this, "Failed to add vehicle", Toast.LENGTH_SHORT).show();
                                }
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDeleteVehicle(VehicleModel vehicle, int position) {
        if (vehicle == null || vehicle.getVehicleId() == null) return;

        new AlertDialog.Builder(this)
                .setTitle("Delete Vehicle")
                .setMessage("Are you sure you want to delete " + vehicle.getModel() + " (" + vehicle.getNumber() + ")?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    mDatabase.child("vehicles").child(vehicle.getVehicleId()).removeValue()
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    Toast.makeText(VehicleManagerActivity.this, "Vehicle deleted successfully", Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(VehicleManagerActivity.this, "Failed to delete vehicle", Toast.LENGTH_SHORT).show();
                                }
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onSetDefaultVehicle(VehicleModel vehicle, int position) {
        if (vehicle == null || vehicle.getVehicleId() == null) return;

        mDatabase.child("vehicles")
                .orderByChild("userId")
                .equalTo(userId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            for (DataSnapshot snap : snapshot.getChildren()) {
                                VehicleModel v = snap.getValue(VehicleModel.class);
                                if (v != null && v.getVehicleId() != null) {
                                    boolean isTarget = v.getVehicleId().equals(vehicle.getVehicleId());
                                    mDatabase.child("vehicles").child(v.getVehicleId()).child("default").setValue(isTarget);
                                }
                            }
                            Toast.makeText(VehicleManagerActivity.this, vehicle.getModel() + " set as default vehicle!", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(VehicleManagerActivity.this, "Failed to set default vehicle", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
