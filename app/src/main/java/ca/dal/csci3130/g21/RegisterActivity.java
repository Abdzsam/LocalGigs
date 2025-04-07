package ca.dal.csci3130.g21;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.GeoPoint;

import java.util.Collections;

import ca.dal.csci3130.g21.data.DataLayerFactory;
import ca.dal.csci3130.g21.data.DataLayerType;
import ca.dal.csci3130.g21.data.users.EUserRole;
import ca.dal.csci3130.g21.data.users.IUserDataLayer;
import ca.dal.csci3130.g21.data.users.UserDataModel;

public class RegisterActivity extends AppCompatActivity {
    private EditText name;
    private EditText email;
    private EditText password;

    private FirebaseAuth mAuth;
    private RadioGroup userTypeGroup;
    private IUserDataLayer userDataLayer;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize UI components
        name = findViewById(R.id.name);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        Button registerBtn = findViewById(R.id.registerBtn);
        TextView loginLink = findViewById(R.id.loginLink);
        userTypeGroup = findViewById(R.id.userTypeGroup);
        userDataLayer = DataLayerFactory.getDataLayer(DataLayerType.USERS);

        // Initialize Firebase authentication
        mAuth = FirebaseAuth.getInstance();

        // Handle register button click
        registerBtn.setOnClickListener(v -> registerUser());

        // Redirect to login activity when login link is clicked
        loginLink.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    // Method to handle user registration
    private boolean registerUser() {
        String nameStr = name.getText().toString().trim();
        String emailStr = email.getText().toString().trim();
        String passwordStr = password.getText().toString().trim();

        // Ensure fields are not empty
        if (emailStr.isEmpty() || passwordStr.isEmpty() || nameStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (passwordStr.length() < 6) {
            password.setError("Password must be ≥6 characters");
            password.requestFocus();
            return false;
        }

        // Get selected role
        int selectedId = userTypeGroup.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Please select Employee or Employer", Toast.LENGTH_SHORT).show();
            return false;
        }

        RadioButton selectedRoleButton = findViewById(selectedId);
        String userRole = selectedRoleButton.getText().toString();

        // Register user in Firebase
        mAuth.createUserWithEmailAndPassword(emailStr, passwordStr)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            saveUserToFirestoreDatabase(user.getUid(), nameStr, emailStr, userRole);
                        }
                        Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Registration failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
        return true;
    }

    // Store user information in Firebase Database
    private void saveUserToFirestoreDatabase(String userId, String name, String email, String role) {
        UserDataModel user = new UserDataModel(userId, name, email, EUserRole.fromString(role),0, 0, Collections.emptyList(), new GeoPoint(0.0, 0.0), 12, "",0);
        userDataLayer.createUser(user);
        finish();
    }
}
