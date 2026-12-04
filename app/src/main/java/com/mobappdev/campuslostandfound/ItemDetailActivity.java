package com.mobappdev.campuslostandfound;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class ItemDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ITEM_ID = "extra_item_id";

    private ImageView ivDetailImage;
    private TextView tvDetailTypeBadge, tvDetailStatusBadge, tvDetailName, tvDetailCategoryLocation,
            tvDetailDate, tvDetailReporter, tvDetailDescription;
    private MaterialButton btnContact, btnMarkResolved;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String itemId;
    private Item currentItem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_detail);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        itemId = getIntent().getStringExtra(EXTRA_ITEM_ID);
        if (TextUtils.isEmpty(itemId)) {
            Toast.makeText(this, "Item not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadItemDetails();
    }

    private void initViews() {
        ivDetailImage = findViewById(R.id.ivDetailImage);
        tvDetailTypeBadge = findViewById(R.id.tvDetailTypeBadge);
        tvDetailStatusBadge = findViewById(R.id.tvDetailStatusBadge);
        tvDetailName = findViewById(R.id.tvDetailName);
        tvDetailCategoryLocation = findViewById(R.id.tvDetailCategoryLocation);
        tvDetailDate = findViewById(R.id.tvDetailDate);
        tvDetailReporter = findViewById(R.id.tvDetailReporter);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        btnContact = findViewById(R.id.btnContact);
        btnMarkResolved = findViewById(R.id.btnMarkResolved);
    }

    private void loadItemDetails() {
        db.collection("items").document(itemId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        currentItem = doc.toObject(Item.class);
                        if (currentItem != null) {
                            displayItemData(currentItem);
                        }
                    } else {
                        Toast.makeText(ItemDetailActivity.this, "Item report no longer exists", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(ItemDetailActivity.this, "Error loading details: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void displayItemData(Item item) {
        tvDetailName.setText(item.getItemName());
        tvDetailCategoryLocation.setText(item.getCategory() + " • " + item.getLocation());
        tvDetailDescription.setText(item.getDescription());

        if (item.getCreatedAt() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy - HH:mm", Locale.getDefault());
            tvDetailDate.setText("Reported on " + sdf.format(item.getCreatedAt().toDate()));
        } else {
            tvDetailDate.setText("Reported recently");
        }

        String reporterText = !TextUtils.isEmpty(item.getReporterName()) ?
                item.getReporterName() + " (" + item.getReporterEmail() + ")" :
                item.getReporterEmail();
        tvDetailReporter.setText(reporterText);

        // Report Type Badge
        String type = item.getReportType() != null ? item.getReportType().toUpperCase() : "LOST";
        tvDetailTypeBadge.setText(type);
        int typeColor = "LOST".equals(type) ?
                ContextCompat.getColor(this, R.color.status_lost) :
                ContextCompat.getColor(this, R.color.status_found);
        setBadgeColor(tvDetailTypeBadge, typeColor);

        // Status Badge
        String status = item.getStatus() != null ? item.getStatus().toUpperCase() : "ACTIVE";
        tvDetailStatusBadge.setText(status);
        int statusColor;
        switch (status) {
            case "CLAIMED":
                statusColor = ContextCompat.getColor(this, R.color.status_claimed);
                break;
            case "RETURNED":
            case "CLOSED":
                statusColor = ContextCompat.getColor(this, R.color.text_secondary);
                break;
            case "ACTIVE":
            default:
                statusColor = ContextCompat.getColor(this, R.color.status_active);
                break;
        }
        setBadgeColor(tvDetailStatusBadge, statusColor);

        // Image loading with Base64 Decoding or Glide
        if (!TextUtils.isEmpty(item.getImageUrl())) {
            String imgData = item.getImageUrl();
            if (imgData.startsWith("http://") || imgData.startsWith("https://")) {
                Glide.with(this)
                        .load(imgData)
                        .placeholder(R.drawable.ic_launcher_foreground)
                        .error(R.drawable.ic_launcher_foreground)
                        .fitCenter()
                        .into(ivDetailImage);
            } else {
                try {
                    byte[] decodedBytes = Base64.decode(imgData, Base64.DEFAULT);
                    Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                    if (bitmap != null) {
                        ivDetailImage.setImageBitmap(bitmap);
                    } else {
                        ivDetailImage.setImageResource(R.drawable.ic_launcher_foreground);
                    }
                } catch (Exception e) {
                    ivDetailImage.setImageResource(R.drawable.ic_launcher_foreground);
                }
            }
        } else {
            ivDetailImage.setImageResource(R.drawable.ic_launcher_foreground);
        }

        // Always display Contact Reporter via Email button
        btnContact.setVisibility(View.VISIBLE);
        btnContact.setOnClickListener(v -> contactReporter(item.getReporterEmail(), item.getItemName()));

        // If current user is the owner of this report & item status is ACTIVE, also display Mark as Claimed/Returned button
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null && currentUser.getUid().equals(item.getUserId()) && "ACTIVE".equalsIgnoreCase(status)) {
            btnMarkResolved.setVisibility(View.VISIBLE);
            btnMarkResolved.setOnClickListener(v -> markAsResolved());
        } else {
            btnMarkResolved.setVisibility(View.GONE);
        }
    }

    private void markAsResolved() {
        String newStatus = "LOST".equalsIgnoreCase(currentItem.getReportType()) ? "CLAIMED" : "RETURNED";
        db.collection("items").document(itemId)
                .update("status", newStatus)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(ItemDetailActivity.this, "Status updated to " + newStatus, Toast.LENGTH_SHORT).show();
                    loadItemDetails();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(ItemDetailActivity.this, "Failed to update status: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void contactReporter(String email, String itemName) {
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Reporter email unavailable", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:"));
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{email});
        intent.putExtra(Intent.EXTRA_SUBJECT, "Regarding Campus Lost & Found Item: " + itemName);
        intent.putExtra(Intent.EXTRA_TEXT, "Hello,\n\nI am contacting you regarding your Campus Lost & Found report for: " + itemName + ".\n\nBest regards.");

        try {
            startActivity(Intent.createChooser(intent, "Send Email via..."));
        } catch (Exception e) {
            Toast.makeText(this, "No email client found", Toast.LENGTH_SHORT).show();
        }
    }

    private void setBadgeColor(TextView textView, int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(14f);
        drawable.setColor(color);
        textView.setBackground(drawable);
    }
}