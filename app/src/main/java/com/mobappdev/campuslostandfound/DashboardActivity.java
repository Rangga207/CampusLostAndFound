package com.mobappdev.campuslostandfound;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private static final String TAG = "DashboardActivity";

    private TextView tvDashboardWelcome, tvEmptyDashboard;
    private ImageView ivProfileShortcut;
    private MaterialButton btnReportLost, btnReportFound, btnMyReports;
    private TextInputEditText etDashboardSearch;
    private AutoCompleteTextView actvFilterCategory;
    private RecyclerView rvDashboardItems;
    private ProgressBar pbDashboard;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private ListenerRegistration firestoreListener;

    private ItemAdapter adapter;
    private final List<Item> allItemsList = new ArrayList<>();
    private final List<Item> filteredItemsList = new ArrayList<>();

    private static final String[] FILTER_CATEGORIES = new String[]{
            "All Categories",
            "Electronics",
            "Documents",
            "Clothing",
            "Keys",
            "Accessories",
            "Books",
            "Other"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            redirectToLogin();
            return;
        }

        initViews();
        setupCategoryFilter();
        setupRecyclerView();
        loadUserProfile(currentUser.getUid());
        setupListeners();
        setupRealtimeFirestoreListener();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (firestoreListener != null) {
            firestoreListener.remove();
        }
    }

    private void initViews() {
        tvDashboardWelcome = findViewById(R.id.tvDashboardWelcome);
        tvEmptyDashboard = findViewById(R.id.tvEmptyDashboard);
        ivProfileShortcut = findViewById(R.id.ivProfileShortcut);
        btnReportLost = findViewById(R.id.btnReportLost);
        btnReportFound = findViewById(R.id.btnReportFound);
        btnMyReports = findViewById(R.id.btnMyReports);
        etDashboardSearch = findViewById(R.id.etDashboardSearch);
        actvFilterCategory = findViewById(R.id.actvFilterCategory);
        rvDashboardItems = findViewById(R.id.rvDashboardItems);
        pbDashboard = findViewById(R.id.pbDashboard);
    }

    private void setupCategoryFilter() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                FILTER_CATEGORIES
        );
        actvFilterCategory.setAdapter(adapter);
        actvFilterCategory.setText(FILTER_CATEGORIES[0], false);
    }

    private void setupRecyclerView() {
        adapter = new ItemAdapter(filteredItemsList, item -> {
            Intent intent = new Intent(DashboardActivity.this, ItemDetailActivity.class);
            intent.putExtra(ItemDetailActivity.EXTRA_ITEM_ID, item.getItemId());
            startActivity(intent);
        });

        rvDashboardItems.setLayoutManager(new LinearLayoutManager(this));
        rvDashboardItems.setAdapter(adapter);
    }

    private void loadUserProfile(String uid) {
        db.collection("users").document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class);
                        if (user != null && user.getFullName() != null) {
                            tvDashboardWelcome.setText("Welcome, " + user.getFullName() + "!");
                        }
                    }
                })
                .addOnFailureListener(e -> Log.e(TAG, "Failed to load user info", e));
    }

    private void setupListeners() {
        ivProfileShortcut.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ProfileActivity.class);
            startActivity(intent);
        });

        btnReportLost.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ReportLostActivity.class);
            startActivity(intent);
        });

        btnReportFound.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ReportFoundActivity.class);
            startActivity(intent);
        });

        btnMyReports.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, MyReportsActivity.class);
            startActivity(intent);
        });

        etDashboardSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applySearchAndFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        actvFilterCategory.setOnItemClickListener((parent, view, position, id) -> applySearchAndFilter());
    }

    private void setupRealtimeFirestoreListener() {
        pbDashboard.setVisibility(View.VISIBLE);

        firestoreListener = db.collection("items")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    pbDashboard.setVisibility(View.GONE);

                    if (error != null) {
                        Log.e(TAG, "Firestore Snapshot Listener Error", error);
                        Toast.makeText(DashboardActivity.this, "Error syncing items: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    allItemsList.clear();
                    if (value != null) {
                        for (QueryDocumentSnapshot doc : value) {
                            Item item = doc.toObject(Item.class);
                            allItemsList.add(item);
                        }
                    }

                    applySearchAndFilter();
                });
    }

    private void applySearchAndFilter() {
        String searchQuery = etDashboardSearch.getText() != null ?
                etDashboardSearch.getText().toString().trim().toLowerCase() : "";
        String selectedCategory = actvFilterCategory.getText() != null ?
                actvFilterCategory.getText().toString().trim() : "All Categories";

        filteredItemsList.clear();

        for (Item item : allItemsList) {
            boolean matchesSearch = searchQuery.isEmpty() ||
                    (item.getItemName() != null && item.getItemName().toLowerCase().contains(searchQuery)) ||
                    (item.getLocation() != null && item.getLocation().toLowerCase().contains(searchQuery)) ||
                    (item.getDescription() != null && item.getDescription().toLowerCase().contains(searchQuery));

            boolean matchesCategory = "All Categories".equalsIgnoreCase(selectedCategory) ||
                    (item.getCategory() != null && item.getCategory().equalsIgnoreCase(selectedCategory));

            if (matchesSearch && matchesCategory) {
                filteredItemsList.add(item);
            }
        }

        adapter.updateList(filteredItemsList);

        if (filteredItemsList.isEmpty()) {
            tvEmptyDashboard.setVisibility(View.VISIBLE);
            rvDashboardItems.setVisibility(View.GONE);
        } else {
            tvEmptyDashboard.setVisibility(View.GONE);
            rvDashboardItems.setVisibility(View.VISIBLE);
        }
    }

    private void redirectToLogin() {
        Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}