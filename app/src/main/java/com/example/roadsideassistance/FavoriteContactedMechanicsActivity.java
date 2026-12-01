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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FavoriteContactedMechanicsActivity extends AppCompatActivity implements GarageAdapter.OnMechanicActionListener {

    private RecyclerView rvMechanics;
    private TextView tvEmptyState;
    private ProgressBar progressBar;
    private ChipGroup chipGroupTab;

    private GarageAdapter adapter;
    private final List<GarageModel> favoriteList = new ArrayList<>();
    private final List<GarageModel> contactedList = new ArrayList<>();
    private final List<GarageModel> displayedList = new ArrayList<>();
    private final Set<String> favoriteMechanicIds = new HashSet<>();

    private DatabaseReference mDatabase;
    private String currentTab = "favorites"; // "favorites" or "contacted"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_favorite_contacted_mechanics);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mDatabase = FirebaseDatabase.getInstance().getReference();

        rvMechanics = findViewById(R.id.rvMechanics);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        progressBar = findViewById(R.id.progressBar);
        chipGroupTab = findViewById(R.id.chipGroupTab);

        rvMechanics.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GarageAdapter(displayedList, this);
        rvMechanics.setAdapter(adapter);

        setupTabs();
        loadMechanicsData();
    }

    private void setupTabs() {
        if (chipGroupTab != null) {
            chipGroupTab.setOnCheckedChangeListener((group, checkedId) -> {
                if (checkedId == R.id.chipFavorites) {
                    currentTab = "favorites";
                } else if (checkedId == R.id.chipContacted) {
                    currentTab = "contacted";
                }
                updateDisplayedList();
            });
        }
    }

    private void loadMechanicsData() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            progressBar.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
            tvEmptyState.setText("Please log in to view saved mechanics");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        String userId = currentUser.getUid();

        // 1. Fetch Favorites
        mDatabase.child("favorite_mechanics").child(userId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        favoriteList.clear();
                        favoriteMechanicIds.clear();
                        if (snapshot.exists()) {
                            for (DataSnapshot snap : snapshot.getChildren()) {
                                GarageModel model = snap.getValue(GarageModel.class);
                                if (model != null) {
                                    favoriteList.add(model);
                                    if (model.getId() != null) {
                                        favoriteMechanicIds.add(model.getId());
                                    }
                                }
                            }
                        }
                        if (adapter != null) {
                            adapter.setFavoriteIds(favoriteMechanicIds);
                        }
                        if ("favorites".equalsIgnoreCase(currentTab)) {
                            updateDisplayedList();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });

        // 2. Fetch Contacted Mechanics
        mDatabase.child("contacted_mechanics").child(userId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        contactedList.clear();
                        if (snapshot.exists()) {
                            for (DataSnapshot snap : snapshot.getChildren()) {
                                GarageModel model = snap.getValue(GarageModel.class);
                                if (model != null) {
                                    contactedList.add(model);
                                }
                            }
                        }
                        if ("contacted".equalsIgnoreCase(currentTab)) {
                            updateDisplayedList();
                        }
                        progressBar.setVisibility(View.GONE);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        progressBar.setVisibility(View.GONE);
                    }
                });
    }

    private void updateDisplayedList() {
        displayedList.clear();
        if ("favorites".equalsIgnoreCase(currentTab)) {
            displayedList.addAll(favoriteList);
            if (tvEmptyState != null) {
                tvEmptyState.setText("No favorite mechanics found ❤️");
            }
        } else {
            displayedList.addAll(contactedList);
            if (tvEmptyState != null) {
                tvEmptyState.setText("No contacted mechanics found 📞");
            }
        }

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }

        if (tvEmptyState != null) {
            if (displayedList.isEmpty()) {
                tvEmptyState.setVisibility(View.VISIBLE);
            } else {
                tvEmptyState.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public void onRequestMechanic(GarageModel mechanic, int position) {
        if (mechanic == null) return;
        saveContactedMechanic(mechanic);
        Toast.makeText(this, "Request sent to " + mechanic.getName(), Toast.LENGTH_SHORT).show();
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

    @Override
    public void onMechanicClick(GarageModel mechanic, int position) {
        showMechanicProfileDialog(mechanic);
    }

    @Override
    public void onToggleFavorite(GarageModel mechanic, int position, boolean isFavorite) {
        if (mechanic == null || mechanic.getId() == null) return;

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;

        String userId = currentUser.getUid();
        DatabaseReference favRef = mDatabase.child("favorite_mechanics").child(userId).child(mechanic.getId());

        if (isFavorite) {
            favRef.setValue(mechanic).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(this, "Saved " + mechanic.getName() + " to Favorites! ❤️", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            favRef.removeValue().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(this, "Removed " + mechanic.getName() + " from Favorites", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void saveContactedMechanic(GarageModel mechanic) {
        if (mechanic == null || mechanic.getId() == null) return;
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;
        String userId = currentUser.getUid();
        mDatabase.child("contacted_mechanics").child(userId).child(mechanic.getId()).setValue(mechanic);
    }

    private void showMechanicProfileDialog(GarageModel mechanic) {
        if (mechanic == null) return;

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_mechanic_profile, null);

        TextView tvProfileMechanicName = dialogView.findViewById(R.id.tvProfileMechanicName);
        TextView tvProfileRating = dialogView.findViewById(R.id.tvProfileRating);
        TextView tvProfileAvailability = dialogView.findViewById(R.id.tvProfileAvailability);
        TextView tvProfileSpecialty = dialogView.findViewById(R.id.tvProfileSpecialty);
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
}
