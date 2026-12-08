package com.mobappdev.campuslostandfound;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "RegisterActivity";

    // Single Constant for University Email Domain
    public static final String UNIVERSITY_EMAIL_DOMAIN = "@student.president.ac.id";

    private TextInputEditText etFullName, etStudentId, etEmail, etPassword, etConfirmPassword;
    private AutoCompleteTextView actvMajor;
    private CheckBox cbTerms;
    private MaterialButton btnRegister;
    private ProgressBar pbRegister;
    private TextView tvLoginLink;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private static final String[] MAJORS = new String[]{
            "Informatics",
            "Management",
            "Information System",
            "Industrial Engineering",
            "Accounting",
            "International Relations",
            "Mechanical Engineering",
            "Communication",
            "Law",
            "Visual Communication Design"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews();
        setupMajorDropdown();
        setupListeners();
    }

    private void initViews() {
        etFullName = findViewById(R.id.etFullName);
        etStudentId = findViewById(R.id.etStudentId);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        actvMajor = findViewById(R.id.actvMajor);
        cbTerms = findViewById(R.id.cbTerms);
        btnRegister = findViewById(R.id.btnRegister);
        pbRegister = findViewById(R.id.pbRegister);
        tvLoginLink = findViewById(R.id.tvLoginLink);
    }

    private void setupMajorDropdown() { //make it dropdown
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                MAJORS
        );
        actvMajor.setAdapter(adapter);
    }

    private void setupListeners() {
        btnRegister.setOnClickListener(v -> registerUser());

        tvLoginLink.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void registerUser() {
        String fullName = etFullName.getText() != null ? etFullName.getText().toString().trim() : "";
        String studentId = etStudentId.getText() != null ? etStudentId.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String major = actvMajor.getText() != null ? actvMajor.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
        String confirmPassword = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString() : "";

        // Validation
        if (TextUtils.isEmpty(fullName)) {
            etFullName.setError("Full Name is required");
            etFullName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(studentId)) {
            etStudentId.setError("Student ID is required");
            etStudentId.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Valid university email is required");
            etEmail.requestFocus();
            return;
        }

        if (!email.toLowerCase(Locale.ROOT).endsWith(UNIVERSITY_EMAIL_DOMAIN.toLowerCase(Locale.ROOT))) {
            etEmail.setError("Please use your university email (" + UNIVERSITY_EMAIL_DOMAIN + ")");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(major)) {
            actvMajor.setError("Please select a major");
            actvMajor.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password) || password.length() < 6) { //firebase pw minimum is 6
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }

        if (!cbTerms.isChecked()) {
            Toast.makeText(this, "Please agree to the Terms of Service", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        //firebase Auth Create User then returns a UID
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = mAuth.getCurrentUser();
                        if (firebaseUser != null) {
                            String uid = firebaseUser.getUid();
                            saveUserToFirestore(uid, fullName, studentId, email, major);
                        } else {
                            showLoading(false);
                            Toast.makeText(RegisterActivity.this, "Auth Failed: User is null", Toast.LENGTH_LONG).show();
                        }
                    } else {
                        Exception exception = task.getException();
                        Log.e(TAG, "Registration Auth Error", exception);
                        showLoading(false);

                        //exception if the email already exist
                        if (exception instanceof FirebaseAuthUserCollisionException) {
                            FirebaseUser currentUser = mAuth.getCurrentUser();
                            if (currentUser != null && email.equalsIgnoreCase(currentUser.getEmail())) {
                                saveUserToFirestore(currentUser.getUid(), fullName, studentId, email, major);
                                return;
                            }
                            Toast.makeText(RegisterActivity.this, "This email is already registered. Please login.", Toast.LENGTH_LONG).show();
                        } else {
                            String errorMsg = exception != null ? exception.getMessage() : "Unknown Auth Error";
                            Toast.makeText(RegisterActivity.this, "Auth Error: " + errorMsg, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void saveUserToFirestore(String uid, String fullName, String studentId, String email, String major) {
        User user = new User(fullName, studentId, email, major, Timestamp.now());

        db.collection("users")
                .document(uid)
                .set(user)
                .addOnSuccessListener(aVoid -> {
                    showLoading(false);
                    Toast.makeText(RegisterActivity.this, "Registration successful!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(RegisterActivity.this, DashboardActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Firestore Save Error", e);
                    showLoading(false);
                    Toast.makeText(RegisterActivity.this, "Firestore Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            pbRegister.setVisibility(View.VISIBLE);
            btnRegister.setEnabled(false);
        } else {
            pbRegister.setVisibility(View.GONE);
            btnRegister.setEnabled(true);
        }
    }
}