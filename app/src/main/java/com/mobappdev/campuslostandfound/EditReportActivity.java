package com.mobappdev.campuslostandfound;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EditReportActivity extends AppCompatActivity {

    public static final String EXTRA_ITEM_ID = "extra_item_id";

    private TextInputEditText etEditItemName, etEditLocation, etEditDescription;
    private AutoCompleteTextView actvEditCategory, actvEditStatus;
    private MaterialButton btnSaveEdit;
    private ProgressBar pbEdit;

    private FirebaseFirestore db;
    private String itemId;

    private static final String[] CATEGORIES = new String[]{
            "Electronics", "Documents", "Clothing", "Keys", "Accessories", "Books", "Other"
    };

    private static final String[] STATUSES = new String[]{
            "ACTIVE", "CLAIMED", "RETURNED", "CLOSED"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_report);

        db = FirebaseFirestore.getInstance();

        itemId = getIntent().getStringExtra(EXTRA_ITEM_ID);
        if (TextUtils.isEmpty(itemId)) {
            Toast.makeText(this, "Item ID missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupDropdowns();
        loadExistingData();
        setupListeners();
    }

    private void initViews() {
        etEditItemName = findViewById(R.id.etEditItemName);
        etEditLocation = findViewById(R.id.etEditLocation);
        etEditDescription = findViewById(R.id.etEditDescription);
        actvEditCategory = findViewById(R.id.actvEditCategory);
        actvEditStatus = findViewById(R.id.actvEditStatus);
        btnSaveEdit = findViewById(R.id.btnSaveEdit);
        pbEdit = findViewById(R.id.pbEdit);
    }

    private void setupDropdowns() {
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, CATEGORIES);
        actvEditCategory.setAdapter(catAdapter);

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, STATUSES);
        actvEditStatus.setAdapter(statusAdapter);
    }

    private void loadExistingData() {
        pbEdit.setVisibility(View.VISIBLE);
        db.collection("items").document(itemId)
                .get()
                .addOnSuccessListener(doc -> {
                    pbEdit.setVisibility(View.GONE);
                    if (doc.exists()) {
                        Item item = doc.toObject(Item.class);
                        if (item != null) {
                            etEditItemName.setText(item.getItemName());
                            actvEditCategory.setText(item.getCategory(), false);
                            actvEditStatus.setText(item.getStatus(), false);
                            etEditLocation.setText(item.getLocation());
                            etEditDescription.setText(item.getDescription());
                        }
                    } else {
                        Toast.makeText(EditReportActivity.this, "Item not found", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    pbEdit.setVisibility(View.GONE);
                    Toast.makeText(EditReportActivity.this, "Failed to load data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void setupListeners() {
        btnSaveEdit.setOnClickListener(v -> saveChanges());
    }

    private void saveChanges() {
        String itemName = etEditItemName.getText() != null ? etEditItemName.getText().toString().trim() : "";
        String category = actvEditCategory.getText() != null ? actvEditCategory.getText().toString().trim() : "";
        String status = actvEditStatus.getText() != null ? actvEditStatus.getText().toString().trim() : "";
        String location = etEditLocation.getText() != null ? etEditLocation.getText().toString().trim() : "";
        String description = etEditDescription.getText() != null ? etEditDescription.getText().toString().trim() : "";

        if (TextUtils.isEmpty(itemName)) {
            etEditItemName.setError("Item Name required");
            etEditItemName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(location)) {
            etEditLocation.setError("Location required");
            etEditLocation.requestFocus();
            return;
        }

        showLoading(true);

        Map<String, Object> updates = new HashMap<>();
        updates.put("itemName", itemName);
        updates.put("category", category);
        updates.put("status", status);
        updates.put("location", location);
        updates.put("description", description);
        updates.put("updatedAt", Timestamp.now());

        db.collection("items").document(itemId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    showLoading(false);
                    Toast.makeText(EditReportActivity.this, "Report updated successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(EditReportActivity.this, "Failed to update: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            pbEdit.setVisibility(View.VISIBLE);
            btnSaveEdit.setEnabled(false);
        } else {
            pbEdit.setVisibility(View.GONE);
            btnSaveEdit.setEnabled(true);
        }
    }
}