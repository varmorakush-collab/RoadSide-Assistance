package com.example.roadsideassistance;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView tvUserInfo = findViewById(R.id.tvUserInfo);
        MaterialButton btnRequestBattery = findViewById(R.id.btnRequestBattery);
        MaterialButton btnRequestFuel = findViewById(R.id.btnRequestFuel);
        MaterialButton btnRequestTowing = findViewById(R.id.btnRequestTowing);
        MaterialButton btnRequestVehicleIssue = findViewById(R.id.btnRequestVehicleIssue);
        MaterialButton btnRequestFlatTire = findViewById(R.id.btnRequestFlatTire);
        View cardRequestBattery = findViewById(R.id.cardRequestBattery);
        View cardRequestFuel = findViewById(R.id.cardRequestFuel);
        View cardRequestTowing = findViewById(R.id.cardRequestTowing);
        View cardRequestVehicleIssue = findViewById(R.id.cardRequestVehicleIssue);
        View cardRequestFlatTire = findViewById(R.id.cardRequestFlatTire);

        MaterialButton btnNearbyGarages = findViewById(R.id.btnNearbyGarages);
        View cardNearbyGarages = findViewById(R.id.cardNearbyGarages);

        MaterialButton btnFavoriteMechanics = findViewById(R.id.btnFavoriteMechanics);
        View cardFavoriteMechanics = findViewById(R.id.cardFavoriteMechanics);

        MaterialButton btnBatteryHistory = findViewById(R.id.btnBatteryHistory);
        MaterialButton btnFuelHistory = findViewById(R.id.btnFuelHistory);
        MaterialButton btnTowingHistory = findViewById(R.id.btnTowingHistory);
        MaterialButton btnVehicleIssueHistory = findViewById(R.id.btnVehicleIssueHistory);
        MaterialButton btnFlatTireHistory = findViewById(R.id.btnFlatTireHistory);
        MaterialButton btnCompletedArchive = findViewById(R.id.btnCompletedArchive);
        MaterialButton btnManageVehicles = findViewById(R.id.btnManageVehicles);
        View cardBatteryHistory = findViewById(R.id.cardBatteryHistory);
        View cardFuelHistory = findViewById(R.id.cardFuelHistory);
        View cardTowingHistory = findViewById(R.id.cardTowingHistory);
        View cardVehicleIssueHistory = findViewById(R.id.cardVehicleIssueHistory);
        View cardFlatTireHistory = findViewById(R.id.cardFlatTireHistory);
        View cardCompletedArchive = findViewById(R.id.cardCompletedArchive);
        View cardManageVehicles = findViewById(R.id.cardManageVehicles);

        MaterialButton btnViewProfile = findViewById(R.id.btnViewProfile);
        MaterialButton btnChangePassword = findViewById(R.id.btnChangePassword);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && user.getEmail() != null) {
            tvUserInfo.setText("Logged in as: " + user.getEmail());
        } else {
            tvUserInfo.setText("Welcome to Roadside Assistance!");
        }

        View.OnClickListener vehicleIssueListener = v -> {
            Intent intent = new Intent(MainActivity.this, RequestVehicleIssueActivity.class);
            startActivity(intent);
        };
        if (btnRequestVehicleIssue != null) btnRequestVehicleIssue.setOnClickListener(vehicleIssueListener);
        if (cardRequestVehicleIssue != null) cardRequestVehicleIssue.setOnClickListener(vehicleIssueListener);

        View.OnClickListener flatTireListener = v -> {
            Intent intent = new Intent(MainActivity.this, RequestFlatTireActivity.class);
            startActivity(intent);
        };
        if (btnRequestFlatTire != null) btnRequestFlatTire.setOnClickListener(flatTireListener);
        if (cardRequestFlatTire != null) cardRequestFlatTire.setOnClickListener(flatTireListener);

        View.OnClickListener batteryListener = v -> {
            Intent intent = new Intent(MainActivity.this, RequestBatteryActivity.class);
            startActivity(intent);
        };
        btnRequestBattery.setOnClickListener(batteryListener);
        if (cardRequestBattery != null) cardRequestBattery.setOnClickListener(batteryListener);

        View.OnClickListener fuelListener = v -> {
            Intent intent = new Intent(MainActivity.this, RequestFuelActivity.class);
            startActivity(intent);
        };
        btnRequestFuel.setOnClickListener(fuelListener);
        if (cardRequestFuel != null) cardRequestFuel.setOnClickListener(fuelListener);

        View.OnClickListener towingListener = v -> {
            Intent intent = new Intent(MainActivity.this, RequestTowingActivity.class);
            startActivity(intent);
        };
        btnRequestTowing.setOnClickListener(towingListener);
        if (cardRequestTowing != null) cardRequestTowing.setOnClickListener(towingListener);

        View.OnClickListener garagesListener = v -> {
            Intent intent = new Intent(MainActivity.this, GarageListActivity.class);
            startActivity(intent);
        };
        if (btnNearbyGarages != null) btnNearbyGarages.setOnClickListener(garagesListener);
        if (cardNearbyGarages != null) cardNearbyGarages.setOnClickListener(garagesListener);

        View.OnClickListener favoriteMechanicsListener = v -> {
            Intent intent = new Intent(MainActivity.this, FavoriteContactedMechanicsActivity.class);
            startActivity(intent);
        };
        if (btnFavoriteMechanics != null) btnFavoriteMechanics.setOnClickListener(favoriteMechanicsListener);
        if (cardFavoriteMechanics != null) cardFavoriteMechanics.setOnClickListener(favoriteMechanicsListener);

        View.OnClickListener batteryHistoryListener = v -> {
            Intent intent = new Intent(MainActivity.this, BatteryRequestHistoryActivity.class);
            startActivity(intent);
        };
        btnBatteryHistory.setOnClickListener(batteryHistoryListener);
        if (cardBatteryHistory != null) cardBatteryHistory.setOnClickListener(batteryHistoryListener);

        View.OnClickListener fuelHistoryListener = v -> {
            Intent intent = new Intent(MainActivity.this, FuelRequestHistoryActivity.class);
            startActivity(intent);
        };
        btnFuelHistory.setOnClickListener(fuelHistoryListener);
        if (cardFuelHistory != null) cardFuelHistory.setOnClickListener(fuelHistoryListener);

        View.OnClickListener towingHistoryListener = v -> {
            Intent intent = new Intent(MainActivity.this, TowingRequestHistoryActivity.class);
            startActivity(intent);
        };
        if (btnTowingHistory != null) btnTowingHistory.setOnClickListener(towingHistoryListener);
        if (cardTowingHistory != null) cardTowingHistory.setOnClickListener(towingHistoryListener);

        View.OnClickListener vehicleIssueHistoryListener = v -> {
            Intent intent = new Intent(MainActivity.this, VehicleIssueRequestHistoryActivity.class);
            startActivity(intent);
        };
        if (btnVehicleIssueHistory != null) btnVehicleIssueHistory.setOnClickListener(vehicleIssueHistoryListener);
        if (cardVehicleIssueHistory != null) cardVehicleIssueHistory.setOnClickListener(vehicleIssueHistoryListener);

        View.OnClickListener flatTireHistoryListener = v -> {
            Intent intent = new Intent(MainActivity.this, FlatTireRequestHistoryActivity.class);
            startActivity(intent);
        };
        if (btnFlatTireHistory != null) btnFlatTireHistory.setOnClickListener(flatTireHistoryListener);
        if (cardFlatTireHistory != null) cardFlatTireHistory.setOnClickListener(flatTireHistoryListener);

        View.OnClickListener completedArchiveListener = v -> {
            Intent intent = new Intent(MainActivity.this, AllCompletedRequestsActivity.class);
            startActivity(intent);
        };
        if (btnCompletedArchive != null) btnCompletedArchive.setOnClickListener(completedArchiveListener);
        if (cardCompletedArchive != null) cardCompletedArchive.setOnClickListener(completedArchiveListener);

        View.OnClickListener manageVehiclesListener = v -> {
            Intent intent = new Intent(MainActivity.this, VehicleManagerActivity.class);
            startActivity(intent);
        };
        if (btnManageVehicles != null) btnManageVehicles.setOnClickListener(manageVehiclesListener);
        if (cardManageVehicles != null) cardManageVehicles.setOnClickListener(manageVehiclesListener);

        btnViewProfile.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
            startActivity(intent);
        });

        btnChangePassword.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ChangePasswordActivity.class);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Toast.makeText(MainActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
