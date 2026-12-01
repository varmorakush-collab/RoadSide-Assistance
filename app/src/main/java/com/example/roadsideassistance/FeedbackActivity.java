package com.example.roadsideassistance;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class FeedbackActivity extends AppCompatActivity {

    private RatingBar ratingBar;
    private TextInputEditText etFeedbackComment;
    private MaterialButton btnSubmitFeedback;
    private ProgressBar progressBar;
    private String requestId;
    private String mechanicId;
    private String mechanicName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_feedback);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        requestId = getIntent().getStringExtra("requestId");
        mechanicId = getIntent().getStringExtra("mechanicId");
        mechanicName = getIntent().getStringExtra("mechanicName");

        TextView tvFeedbackTitle = findViewById(R.id.tvFeedbackTitle);
        if (mechanicName != null && !mechanicName.isEmpty()) {
            if (tvFeedbackTitle != null) {
                tvFeedbackTitle.setText("Rate " + mechanicName);
            }
        }

        ratingBar = findViewById(R.id.ratingBar);
        etFeedbackComment = findViewById(R.id.etFeedbackComment);
        btnSubmitFeedback = findViewById(R.id.btnSubmitFeedback);
        progressBar = findViewById(R.id.progressBar);

        btnSubmitFeedback.setOnClickListener(v -> submitFeedback());
    }

    private void submitFeedback() {
        float rating = ratingBar.getRating();
        String comment = etFeedbackComment.getText() != null ? etFeedbackComment.getText().toString().trim() : "";

        if (rating <= 0) {
            Toast.makeText(this, "Please select a star rating", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String userId = currentUser != null ? currentUser.getUid() : "anonymous";
        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference();
        String feedbackId = dbRef.child("feedback").push().getKey();
        if (feedbackId == null) {
            feedbackId = "fb_" + System.currentTimeMillis();
        }
        final String finalFeedbackId = feedbackId;

        FeedbackModel feedback = new FeedbackModel(finalFeedbackId, requestId != null ? requestId : mechanicId, userId, rating, comment, System.currentTimeMillis());

        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        btnSubmitFeedback.setEnabled(false);

        dbRef.child("feedback").child(finalFeedbackId).setValue(feedback)
                .addOnCompleteListener(task -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    btnSubmitFeedback.setEnabled(true);

                    if (task.isSuccessful()) {
                        if (requestId != null && !requestId.isEmpty()) {
                            dbRef.child("battery_requests").child(requestId).child("feedback").setValue(feedback);
                        }
                        if (mechanicId != null && !mechanicId.isEmpty()) {
                            dbRef.child("mechanic_feedback").child(mechanicId).child(finalFeedbackId).setValue(feedback);
                        }

                        String msgTitle = mechanicName != null ? "Feedback for " + mechanicName + " Submitted! ⭐" : "Feedback Submitted Successfully! ⭐";
                        new AlertDialog.Builder(FeedbackActivity.this)
                                .setTitle(msgTitle)
                                .setMessage("Thank you for giving a " + ((int) rating) + "-star rating! Your review has been saved successfully.")
                                .setIcon(R.drawable.ic_check_circle)
                                .setCancelable(false)
                                .setPositiveButton("OK", (dialog, which) -> {
                                    dialog.dismiss();
                                    finish();
                                })
                                .show();
                    } else {
                        Toast.makeText(FeedbackActivity.this, "Failed to submit feedback. Try again.", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
