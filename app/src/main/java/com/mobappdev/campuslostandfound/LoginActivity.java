package com.mobappdev.campuslostandfound;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Locale;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    // make sure the user use University Email Domain
    public static final String UNIVERSITY_EMAIL_DOMAIN = "@student.president.ac.id";

    private TextInputEditText etLoginEmail, etLoginPassword;
    private MaterialButton btnLogin;
    private ProgressBar pbLogin;
    private TextView tvRegisterLink;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        // To check the session, if user is already logged in, directly go to Dashboard
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            navigateToDashboard();
            return;
        }

        initViews();
        setupListeners();
    }

    private void initViews() {
        //finds every box and button from the XML by its ID
        etLoginEmail = findViewById(R.id.etLoginEmail);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        pbLogin = findViewById(R.id.pbLogin);
        tvRegisterLink = findViewById(R.id.tvRegisterLink);
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v -> loginUser());

        tvRegisterLink.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void loginUser() {
        String email = etLoginEmail.getText() != null ? etLoginEmail.getText().toString().trim() : "";
        String password = etLoginPassword.getText() != null ? etLoginPassword.getText().toString() : "";

        //make sure the pattern is actually email form or not empty
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etLoginEmail.setError("Valid university email is required");
            etLoginEmail.requestFocus(); //moves the cursor to the error box
            return;
        }

        //make sure the user input university email
        if (!email.toLowerCase(Locale.ROOT).endsWith(UNIVERSITY_EMAIL_DOMAIN.toLowerCase(Locale.ROOT))) {
            etLoginEmail.setError("Please use your university email (" + UNIVERSITY_EMAIL_DOMAIN + ")");
            etLoginEmail.requestFocus();
            return;
        }

        //make sure the password is not empty
        if (TextUtils.isEmpty(password)) {
            etLoginPassword.setError("Password is required");
            etLoginPassword.requestFocus();
            return;
        }

        showLoading(true); //to prevent spamming

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        showLoading(false);
                        Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();
                        navigateToDashboard();
                    } else {
                        showLoading(false);
                        Exception exception = task.getException();
                        Log.e(TAG, "Login Error", exception);
                        String errorMsg = exception != null ? exception.getMessage() : "Authentication failed";
                        Toast.makeText(LoginActivity.this, "Login Error: " + errorMsg, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void navigateToDashboard() {
        Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); //throw away all the old screens (login)
        startActivity(intent);
        finish(); //close the login screen
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            pbLogin.setVisibility(View.VISIBLE);
            btnLogin.setEnabled(false);
        } else {
            pbLogin.setVisibility(View.GONE);
            btnLogin.setEnabled(true);
        }
    }
}