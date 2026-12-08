package com.mobappdev.campuslostandfound;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileName, tvProfileEmail, tvProfileStudentId, tvProfileMajor, tvProfileMemberSince;
    private TextView tvStatTotal, tvStatActive, tvStatResolved;
    private MaterialButton btnProfileLogout;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews();
        loadProfileAndStats();
        setupListeners();
    }

    private void initViews() {
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvProfileStudentId = findViewById(R.id.tvProfileStudentId);
        tvProfileMajor = findViewById(R.id.tvProfileMajor);
        tvProfileMemberSince = findViewById(R.id.tvProfileMemberSince);

        tvStatTotal = findViewById(R.id.tvStatTotal);
        tvStatActive = findViewById(R.id.tvStatActive);
        tvStatResolved = findViewById(R.id.tvStatResolved);

        btnProfileLogout = findViewById(R.id.btnProfileLogout);
    }

    private void loadProfileAndStats() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            finish();
            return;
        }

        String uid = currentUser.getUid();

        //load the user details
        db.collection("users").document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        User user = doc.toObject(User.class);
                        if (user != null) {
                            tvProfileName.setText(user.getFullName());
                            tvProfileEmail.setText(user.getEmail());
                            tvProfileStudentId.setText("Student ID: " + user.getStudentId());
                            tvProfileMajor.setText("Major: " + user.getMajor());

                            if (user.getCreatedAt() != null) {
                                SimpleDateFormat sdf = new SimpleDateFormat("MMM yyyy", Locale.getDefault());
                                tvProfileMemberSince.setText("Member Since: " + sdf.format(user.getCreatedAt().toDate())); //took from the time stamp
                            }
                        }
                    }
                });

        //load the user Stats
        db.collection("items")
                .whereEqualTo("userId", uid)
                .get()
                .addOnSuccessListener(querySnapshots -> {
                    int total = querySnapshots.size();
                    int active = 0;
                    int resolved = 0;

                    for (QueryDocumentSnapshot doc : querySnapshots) {
                        String status = doc.getString("status");
                        if ("ACTIVE".equalsIgnoreCase(status)) {
                            active++;
                        } else if ("CLAIMED".equalsIgnoreCase(status) || "RETURNED".equalsIgnoreCase(status) || "CLOSED".equalsIgnoreCase(status)) {
                            resolved++;
                        }
                    }

                    tvStatTotal.setText(String.valueOf(total));
                    tvStatActive.setText(String.valueOf(active));
                    tvStatResolved.setText(String.valueOf(resolved));
                });
    }

    private void setupListeners() {
        btnProfileLogout.setOnClickListener(v -> {
            //Login screen with old screens cleared, so back can't re-enter the account
            mAuth.signOut();
            Toast.makeText(ProfileActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}