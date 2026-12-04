package com.mobappdev.campuslostandfound;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;

public class MainActivity extends AppCompatActivity {

    private MaterialButton btnLoginMain, btnRegisterMain;
    private TextView tvFirebaseStatus;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        // Session Auto-Check: If user logged in, go straight to Dashboard
        if (currentUser != null) {
            Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        testFirebaseConnection();
        setupListeners();
    }

    private void initViews() {
        btnLoginMain = findViewById(R.id.btnLoginMain);
        btnRegisterMain = findViewById(R.id.btnRegisterMain);
        tvFirebaseStatus = findViewById(R.id.tvFirebaseStatus);
    }

    private void testFirebaseConnection() {
        try {
            FirebaseApp.initializeApp(this);
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            FirebaseStorage storage = FirebaseStorage.getInstance();

            if (mAuth != null && db != null && storage != null) {
                tvFirebaseStatus.setText("Firebase Services Connected");
                tvFirebaseStatus.setTextColor(getResources().getColor(R.color.status_found, getTheme()));
            } else {
                tvFirebaseStatus.setText("Firebase SDK pending.");
            }
        } catch (Exception e) {
            tvFirebaseStatus.setText("Firebase Error: " + e.getMessage());
            tvFirebaseStatus.setTextColor(getResources().getColor(R.color.status_lost, getTheme()));
        }
    }

    private void setupListeners() {
        btnLoginMain.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
        });

        btnRegisterMain.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }
}