
package com.example.movietheatermanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;

import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    Button btnRegister, btnLogin;
    EditText txtUsername, txtPassword;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtUsername = findViewById(R.id.txtUsername);
        txtPassword = findViewById(R.id.txtPassword);
        btnRegister = findViewById(R.id.btnRegister);
        btnLogin = findViewById(R.id.btnLogin);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnRegister.setOnClickListener(v -> {

            String email = txtUsername.getText().toString().trim();
            String password = txtPassword.getText().toString();

            if (TextUtils.isEmpty(email) ||
                    TextUtils.isEmpty(password)) {

                showMessage("Input email and password");

            } else if (password.length() < 6) {

                showMessage("Password must be at least 6 characters");

            } else {

                registerUser(email, password);
            }
        });

        btnLogin.setOnClickListener(v -> {

            String email = txtUsername.getText().toString().trim();
            String password = txtPassword.getText().toString();

            if (TextUtils.isEmpty(email) ||
                    TextUtils.isEmpty(password)) {

                showMessage("Input email and password");

            } else {

                loginUser(email, password);
            }
        });
    }

    private void registerUser(String email, String password) {

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser firebaseUser = auth.getCurrentUser();

                        if (firebaseUser == null) {
                            showMessage("Registration failed");
                            return;
                        }

                        String userId = firebaseUser.getUid();

                        Map<String, Object> user = new HashMap<>();
                        user.put("email", email);
                        user.put("role", "customer");
                        user.put("createdAt", FieldValue.serverTimestamp());

                        db.collection("users")
                                .document(userId)
                                .set(user)
                                .addOnSuccessListener(unused -> {

                                    showMessage("Registration Succeeded!");

                                    txtUsername.setText("");
                                    txtPassword.setText("");

                                    auth.signOut();
                                })
                                .addOnFailureListener(e -> {

                                    showMessage(
                                            "Profile save failed: " +
                                                    e.getMessage()
                                    );
                                });

                    } else {

                        showMessage("Registration Failed: " +
                                task.getException().getMessage());
                    }
                });
    }

    private void loginUser(String email, String password) {

        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser firebaseUser = auth.getCurrentUser();

                        if (firebaseUser == null) {
                            showMessage("Login failed");
                            return;
                        }

                        String userId = firebaseUser.getUid();

                        db.collection("users")
                                .document(userId)
                                .get()
                                .addOnSuccessListener(document -> {

                                    if (document.exists()) {

                                        String role = document.getString("role");

                                        if ("admin".equals(role)) {

                                            openDashboard(AdminDashboardActivity.class);

                                        } else if ("customer".equals(role)) {

                                            openDashboard(CustomerDashboardActivity.class);

                                        } else {

                                            auth.signOut();
                                            showMessage("Invalid user role");
                                        }

                                    } else {

                                        auth.signOut();
                                        showMessage("User profile not found");
                                    }
                                })
                                .addOnFailureListener(e -> {

                                    auth.signOut();
                                    showMessage("Failed to retrieve profile: " +
                                            e.getMessage());
                                });

                    } else {

                        showMessage("Login Failed: " +
                                task.getException().getMessage());
                    }
                });
    }

    private void openDashboard(Class<?> dashboardClass) {

        Intent intent = new Intent(MainActivity.this, dashboardClass);
        startActivity(intent);

        finish();
    }

    private void showMessage(String message) {

        Toast.makeText(
                getApplicationContext(),
                message,
                Toast.LENGTH_LONG
        ).show();
    }
}
