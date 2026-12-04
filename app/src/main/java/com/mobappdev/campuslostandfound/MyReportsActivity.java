package com.mobappdev.campuslostandfound;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.storage.FirebaseStorage;

import java.util.ArrayList;
import java.util.List;

public class MyReportsActivity extends AppCompatActivity {

    private RecyclerView rvMyReports;
    private TextView tvEmptyMyReports;
    private ProgressBar pbMyReports;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseStorage storage;

    private ItemAdapter adapter;
    private List<Item> myItemsList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reports);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        initViews();
        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMyReports();
    }

    private void initViews() {
        rvMyReports = findViewById(R.id.rvMyReports);
        tvEmptyMyReports = findViewById(R.id.tvEmptyMyReports);
        pbMyReports = findViewById(R.id.pbMyReports);
    }

    private void setupRecyclerView() {
        myItemsList = new ArrayList<>();
        adapter = new ItemAdapter(myItemsList, this::showOptionsDialog);
        rvMyReports.setLayoutManager(new LinearLayoutManager(this));
        rvMyReports.setAdapter(adapter);
    }

    private void loadMyReports() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            finish();
            return;
        }

        pbMyReports.setVisibility(View.VISIBLE);

        db.collection("items")
                .whereEqualTo("userId", currentUser.getUid())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    pbMyReports.setVisibility(View.GONE);
                    myItemsList.clear();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Item item = doc.toObject(Item.class);
                        myItemsList.add(item);
                    }

                    adapter.updateList(myItemsList);

                    if (myItemsList.isEmpty()) {
                        tvEmptyMyReports.setVisibility(View.VISIBLE);
                        rvMyReports.setVisibility(View.GONE);
                    } else {
                        tvEmptyMyReports.setVisibility(View.GONE);
                        rvMyReports.setVisibility(View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    pbMyReports.setVisibility(View.GONE);
                    Toast.makeText(MyReportsActivity.this, "Error loading reports: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showOptionsDialog(Item item) {
        CharSequence[] options = new CharSequence[]{"View Details", "Edit Report", "Delete Report"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(item.getItemName());
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0: // View Details
                    Intent detailIntent = new Intent(MyReportsActivity.this, ItemDetailActivity.class);
                    detailIntent.putExtra(ItemDetailActivity.EXTRA_ITEM_ID, item.getItemId());
                    startActivity(detailIntent);
                    break;
                case 1: // Edit Report
                    Intent editIntent = new Intent(MyReportsActivity.this, EditReportActivity.class);
                    editIntent.putExtra(EditReportActivity.EXTRA_ITEM_ID, item.getItemId());
                    startActivity(editIntent);
                    break;
                case 2: // Delete Report
                    confirmDelete(item);
                    break;
            }
        });
        builder.show();
    }

    private void confirmDelete(Item item) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Report")
                .setMessage("Are you sure you want to permanently delete this report?")
                .setPositiveButton("Delete", (dialog, which) -> deleteItem(item))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteItem(Item item) {
        pbMyReports.setVisibility(View.VISIBLE);

        // Delete from Firestore
        db.collection("items").document(item.getItemId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    // Delete image from storage if present
                    if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
                        try {
                            storage.getReferenceFromUrl(item.getImageUrl()).delete();
                        } catch (Exception ignored) {
                        }
                    }
                    pbMyReports.setVisibility(View.GONE);
                    Toast.makeText(MyReportsActivity.this, "Report deleted successfully", Toast.LENGTH_SHORT).show();
                    loadMyReports();
                })
                .addOnFailureListener(e -> {
                    pbMyReports.setVisibility(View.GONE);
                    Toast.makeText(MyReportsActivity.this, "Failed to delete: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}