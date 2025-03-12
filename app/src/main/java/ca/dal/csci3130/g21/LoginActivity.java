package ca.dal.csci3130.g21;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.firebase.auth.FirebaseAuth;

import ca.dal.csci3130.g21.ui.profileCard.ProfileCardView;

public class LoginActivity extends AppCompatActivity {
    private EditText loginEmail, loginPassword;
    private Button loginBtn;
    private TextView registerLink;
    private FirebaseAuth mAuth;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initializing UI elements
        loginEmail = findViewById(R.id.loginEmail);
        loginPassword = findViewById(R.id.loginPassword);
        loginBtn = findViewById(R.id.loginBtn);
        registerLink = findViewById(R.id.registerLink);
        progressBar = findViewById(R.id.progressBar);

        // Initializing Firebase authentication
        mAuth = FirebaseAuth.getInstance();

        // If user is already logged in, redirect to MainActivity
        if (mAuth.getCurrentUser() != null) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
        }

        // Handle login button click
        loginBtn.setOnClickListener(v -> loginUser());

        // Handle register link click, redirect to RegisterActivity
        registerLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            finish();
        });
    }

    // Method to handle user login with email and password
    private void loginUser() {
        String emailStr = loginEmail.getText().toString().trim();
        String passwordStr = loginPassword.getText().toString().trim();

        // Validate email and password fields
        if (TextUtils.isEmpty(emailStr)) {
            loginEmail.setError("Email is required");
            loginEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(passwordStr)) {
            loginPassword.setError("Password is required");
            loginPassword.requestFocus();
            return;
        }

        if (passwordStr.length() < 6) {
            loginPassword.setError("Password must be ≥6 characters");
            loginPassword.requestFocus();
            return;
        }

        // Show progress bar while login request is processed
        progressBar.setVisibility(View.VISIBLE);

        // Authenticate user with Firebase
        mAuth.signInWithEmailAndPassword(emailStr, passwordStr)
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    } else {
                        String error = task.getException() != null ?
                                task.getException().getMessage() : "Unknown error occurred";
                        Toast.makeText(LoginActivity.this, "Login failed: " + error, Toast.LENGTH_LONG).show();
                    }
                });
    }
}
