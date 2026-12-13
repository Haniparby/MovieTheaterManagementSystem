package com.example.movietheatermanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminDashboardActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private TextView txtAdminEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        txtAdminEmail = findViewById(R.id.txtAdminEmail);

        Button btnManageMovies = findViewById(R.id.btnManageMovies);
        Button btnManageSchedules = findViewById(R.id.btnManageSchedules);
        Button btnManageSeats = findViewById(R.id.btnManageSeats);
        Button btnManageWatchers = findViewById(R.id.btnManageWatchers);
        Button btnLogout = findViewById(R.id.btnLogout);

        btnManageMovies.setOnClickListener(v ->
                startActivity(new Intent(this, ManageMoviesActivity.class)));

        btnManageSchedules.setOnClickListener(v ->
                startActivity(new Intent(this, ManageSchedulesActivity.class)));

        btnManageSeats.setOnClickListener(v ->
                startActivity(new Intent(this, ManageSeatsActivity.class)));

        btnManageWatchers.setOnClickListener(v ->
                startActivity(new Intent(this, ManageWatchersActivity.class)));

        btnLogout.setOnClickListener(v -> logout());

        loadAdminData();
    }

    private void loadAdminData() {

        if (auth.getCurrentUser() == null) {
            logout();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        String email = document.getString("email");

                        if (email != null) {
                            txtAdminEmail.setText(email);
                        }
                    }
                });
    }

    private void logout() {

        auth.signOut();

        Intent intent = new Intent(
                AdminDashboardActivity.this,
                MainActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
