package com.example.roadsideassistance;

import android.content.Intent;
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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AllCompletedRequestsActivity extends AppCompatActivity implements RequestHistoryAdapter.OnRequestActionListener {

    private RecyclerView rvRequests;
    private TextView tvEmptyState;
    private ProgressBar progressBar;

    private final List<BatteryRequest> completedRequests = new ArrayList<>();
    private RequestHistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_all_completed_requests);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        rvRequests = findViewById(R.id.rvRequests);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        progressBar = findViewById(R.id.progressBar);

        rvRequests.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RequestHistoryAdapter(completedRequests, this);
        rvRequests.setAdapter(adapter);

        loadCompletedRequests();
    }

    private void loadCompletedRequests() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            progressBar.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
            tvEmptyState.setText("Please log in to view completed requests");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        String userId = currentUser.getUid();
        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference();

        String[] tables = {"battery_requests", "fuel_requests", "towing_requests", "vehicle_issue_requests", "flat_tire_requests"};
        completedRequests.clear();

        final int[] loadedCount = {0};

        for (String table : tables) {
            dbRef.child(table)
                    .orderByChild("userId")
                    .equalTo(userId)
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            loadedCount[0]++;
                            if (snapshot.exists()) {
                                for (DataSnapshot reqSnap : snapshot.getChildren()) {
                                    BatteryRequest req = reqSnap.getValue(BatteryRequest.class);
                                    if (req != null && "completed".equalsIgnoreCase(req.getStatus())) {
                                        completedRequests.add(req);
                                    }
                                }
                            }

                            if (loadedCount[0] == tables.length) {
                                progressBar.setVisibility(View.GONE);
                                Collections.sort(completedRequests, (r1, r2) -> Long.compare(r2.getCreatedAt(), r1.getCreatedAt()));
                                adapter.notifyDataSetChanged();

                                if (completedRequests.isEmpty()) {
                                    tvEmptyState.setVisibility(View.VISIBLE);
                                    tvEmptyState.setText("No completed requests found");
                                } else {
                                    tvEmptyState.setVisibility(View.GONE);
                                }
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            loadedCount[0]++;
                            if (loadedCount[0] == tables.length) {
                                progressBar.setVisibility(View.GONE);
                                if (completedRequests.isEmpty()) {
                                    tvEmptyState.setVisibility(View.VISIBLE);
                                    tvEmptyState.setText("No completed requests found");
                                }
                            }
                        }
                    });
        }
    }

    @Override
    public void onEdit(BatteryRequest request, int position) {
        Toast.makeText(this, "Completed requests cannot be edited", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onCancel(BatteryRequest request, int position) {
        Toast.makeText(this, "Completed requests cannot be cancelled", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onFeedback(BatteryRequest request, int position) {
        if (request == null || request.getRequestId() == null) return;
        Intent intent = new Intent(AllCompletedRequestsActivity.this, FeedbackActivity.class);
        intent.putExtra("requestId", request.getRequestId());
        startActivity(intent);
    }

    @Override
    public void onMarkCompleted(BatteryRequest request, int position) {
        Toast.makeText(this, "Request is already completed", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onContactService(BatteryRequest request, int position) {
        if (request == null) return;
        String techInfo = request.getAssignedTechnician();
        String phoneNumber = "+919876543210";

        if (techInfo != null) {
            java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("\\+?\\d{10,12}").matcher(techInfo);
            if (matcher.find()) {
                phoneNumber = matcher.group();
            }
        }

        try {
            Intent dialIntent = new Intent(Intent.ACTION_DIAL);
            dialIntent.setData(android.net.Uri.parse("tel:" + phoneNumber));
            startActivity(dialIntent);
        } catch (Exception e) {
            Toast.makeText(this, "Unable to open phone dialer", Toast.LENGTH_SHORT).show();
        }
    }
}
