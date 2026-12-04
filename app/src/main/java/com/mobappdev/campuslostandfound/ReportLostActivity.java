package com.mobappdev.campuslostandfound;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ReportLostActivity extends AppCompatActivity {

    private static final String TAG = "ReportLostActivity";

    private TextInputEditText etItemName, etLocation, etDescription;
    private AutoCompleteTextView actvCategory;
    private ImageView ivItemPreview;
    private MaterialButton btnTakePhoto, btnSelectGallery, btnSubmit;
    private ProgressBar pbSubmit;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private Uri selectedImageUri;
    private Uri cameraImageUri;

    private static final String[] CATEGORIES = new String[]{
            "Electronics",
            "Documents",
            "Clothing",
            "Keys",
            "Accessories",
            "Books",
            "Other"
    };

    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<Uri> cameraLauncher;
    private ActivityResultLauncher<String> cameraPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_lost);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews();
        setupCategoryDropdown();
        setupLaunchers();
        setupListeners();
    }

    private void initViews() {
        etItemName = findViewById(R.id.etItemName);
        etLocation = findViewById(R.id.etLocation);
        etDescription = findViewById(R.id.etDescription);
        actvCategory = findViewById(R.id.actvCategory);
        ivItemPreview = findViewById(R.id.ivItemPreview);
        btnTakePhoto = findViewById(R.id.btnTakePhoto);
        btnSelectGallery = findViewById(R.id.btnSelectGallery);
        btnSubmit = findViewById(R.id.btnSubmit);
        pbSubmit = findViewById(R.id.pbSubmit);
    }

    private void setupCategoryDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                CATEGORIES
        );
        actvCategory.setAdapter(adapter);
    }

    private void setupLaunchers() {
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        if (selectedImageUri != null) {
                            ivItemPreview.setImageURI(selectedImageUri);
                        }
                    }
                }
        );

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success && cameraImageUri != null) {
                        selectedImageUri = cameraImageUri;
                        ivItemPreview.setImageURI(selectedImageUri);
                    }
                }
        );

        cameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        openCameraIntent();
                    } else {
                        Toast.makeText(this, "Camera permission is required to take photos.", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void setupListeners() {
        btnSelectGallery.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            galleryLauncher.launch(intent);
        });

        btnTakePhoto.setOnClickListener(v -> launchCamera());

        btnSubmit.setOnClickListener(v -> submitReport());
    }

    private void launchCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCameraIntent();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void openCameraIntent() {
        try {
            File photoFile = createImageFile();
            cameraImageUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    photoFile
            );
            cameraLauncher.launch(cameraImageUri);
        } catch (Exception e) {
            Log.e(TAG, "Camera error", e);
            Toast.makeText(this, "Failed to initialize camera: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (storageDir != null && !storageDir.exists()) {
            boolean created = storageDir.mkdirs();
            if (!created && !storageDir.exists()) {
                Log.w(TAG, "Failed to create storage directories");
            }
        }
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }

    private String convertUriToBase64(Uri uri) {
        try {
            InputStream input = getContentResolver().openInputStream(uri);
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(input, null, options);
            if (input != null) input.close();

            int originalWidth = options.outWidth;
            int originalHeight = options.outHeight;
            if (originalWidth <= 0 || originalHeight <= 0) return "";

            int maxDimension = 800; // Optimal dimension for fast Base64 string transfer
            int sampleSize = 1;

            if (originalWidth > maxDimension || originalHeight > maxDimension) {
                int halfWidth = originalWidth / 2;
                int halfHeight = originalHeight / 2;
                while ((halfWidth / sampleSize) >= maxDimension || (halfHeight / sampleSize) >= maxDimension) {
                    sampleSize *= 2;
                }
            }

            BitmapFactory.Options decodeOptions = new BitmapFactory.Options();
            decodeOptions.inSampleSize = sampleSize;

            input = getContentResolver().openInputStream(uri);
            Bitmap scaledBitmap = BitmapFactory.decodeStream(input, null, decodeOptions);
            if (input != null) input.close();

            if (scaledBitmap == null) return "";

            int w = scaledBitmap.getWidth();
            int h = scaledBitmap.getHeight();
            if (w > maxDimension || h > maxDimension) {
                float ratio = Math.min((float) maxDimension / w, (float) maxDimension / h);
                int newW = Math.round(w * ratio);
                int newH = Math.round(h * ratio);
                Bitmap resized = Bitmap.createScaledBitmap(scaledBitmap, newW, newH, true);
                if (resized != scaledBitmap) {
                    scaledBitmap.recycle();
                    scaledBitmap = resized;
                }
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 75, baos);
            byte[] imageBytes = baos.toByteArray();
            scaledBitmap.recycle();

            return Base64.encodeToString(imageBytes, Base64.NO_WRAP);
        } catch (Exception e) {
            Log.e(TAG, "Error converting image to Base64", e);
            return "";
        }
    }

    private void submitReport() {
        String itemName = etItemName.getText() != null ? etItemName.getText().toString().trim() : "";
        String category = actvCategory.getText() != null ? actvCategory.getText().toString().trim() : "";
        String location = etLocation.getText() != null ? etLocation.getText().toString().trim() : "";
        String description = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";

        if (TextUtils.isEmpty(itemName)) {
            etItemName.setError("Item name is required");
            etItemName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(category)) {
            actvCategory.setError("Please select a category");
            actvCategory.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(location)) {
            etLocation.setError("Location is required");
            etLocation.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(description)) {
            etDescription.setError("Description is required");
            etDescription.requestFocus();
            return;
        }

        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        db.collection("users").document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    String reporterName = doc.exists() && doc.getString("fullName") != null ?
                            doc.getString("fullName") : "Campus Student";
                    String reporterEmail = user.getEmail();

                    // Convert selected photo to Base64 (100% Free Firestore solution)
                    String base64Image = selectedImageUri != null ? convertUriToBase64(selectedImageUri) : "";
                    saveItemToFirestore(user.getUid(), reporterName, reporterEmail, itemName, category, location, description, base64Image);
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(ReportLostActivity.this, "Error fetching user info: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void saveItemToFirestore(String userId, String reporterName, String reporterEmail,
                                     String itemName, String category, String location,
                                     String description, String imageUrl) {

        DocumentReference newDocRef = db.collection("items").document();
        String itemId = newDocRef.getId();
        Timestamp now = Timestamp.now();

        Item item = new Item(
                itemId,
                userId,
                reporterName,
                reporterEmail,
                itemName,
                category,
                description,
                location,
                now,
                imageUrl,
                "LOST",
                "ACTIVE",
                now,
                now
        );

        newDocRef.set(item)
                .addOnSuccessListener(aVoid -> {
                    showLoading(false);
                    Toast.makeText(ReportLostActivity.this, "Lost Item Reported Successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(ReportLostActivity.this, "Failed to save report: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            pbSubmit.setVisibility(View.VISIBLE);
            btnSubmit.setEnabled(false);
        } else {
            pbSubmit.setVisibility(View.GONE);
            btnSubmit.setEnabled(true);
        }
    }
}