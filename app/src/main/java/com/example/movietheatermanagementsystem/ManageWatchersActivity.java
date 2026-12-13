package com.example.movietheatermanagementsystem;

import android.os.Bundle;
import android.view.Gravity;
import android.graphics.Typeface;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ManageWatchersActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private LinearLayout watcherListContainer;
    private TextView txtTotalWatchers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_watchers);

        db = FirebaseFirestore.getInstance();

        watcherListContainer = findViewById(R.id.watcherListContainer);
        txtTotalWatchers = findViewById(R.id.txtTotalWatchers);

        Button btnBack = findViewById(R.id.btnBackDashboard);
        btnBack.setOnClickListener(v -> finish());

        loadWatchers();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (db != null && watcherListContainer != null) {
            loadWatchers();
        }
    }

    private void loadWatchers() {
        db.collection("users")
                .whereEqualTo("role", "customer")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    watcherListContainer.removeAllViews();

                    int total = querySnapshot.size();
                    txtTotalWatchers.setText("Total Customers: " + total);

                    if (total == 0) {
                        TextView emptyText = new TextView(this);
                        emptyText.setText("No customers registered yet.");
                        emptyText.setTextColor(0xFFFFFFFF);
                        emptyText.setTextSize(16);
                        emptyText.setGravity(Gravity.CENTER);
                        emptyText.setPadding(20, 30, 20, 30);

                        watcherListContainer.addView(emptyText);
                        return;
                    }

                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {

                        String email = doc.getString("email");
                        String customerName = doc.getString("customerName");
                        String uid = doc.getId();

                        if (email == null) {
                            email = "No email available";
                        }

                        if (customerName == null || customerName.trim().isEmpty()) {
                            customerName = "Not set";
                        }

                        String registeredDate = "Unknown";

                        Object timestamp = doc.get("createdAt");

                        if (timestamp instanceof com.google.firebase.Timestamp) {
                            Date date = ((com.google.firebase.Timestamp) timestamp).toDate();

                            SimpleDateFormat formatter =
                                    new SimpleDateFormat(
                                            "dd MMM yyyy, HH:mm",
                                            Locale.getDefault()
                                    );

                            registeredDate = formatter.format(date);
                        }

                        addWatcherItem(
                                customerName,
                                email,
                                uid,
                                registeredDate
                        );
                    }

                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Failed to load customers: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    private void addWatcherItem(
            String customerName,
            String email,
            String uid,
            String registeredDate
    ) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(20, 18, 20, 18);
        card.setBackgroundColor(0x55FFFFFF);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, 16);
        card.setLayoutParams(cardParams);

        TextView txtName = new TextView(this);
        txtName.setText(customerName);
        txtName.setTextColor(0xFFFFD180);
        txtName.setTextSize(18);
        txtName.setTypeface(null, Typeface.BOLD);

        TextView txtEmail = new TextView(this);
        txtEmail.setText(email);
        txtEmail.setTextColor(0xFFFFFFFF);
        txtEmail.setTextSize(15);
        txtEmail.setPadding(0, 6, 0, 0);

        TextView txtUid = new TextView(this);
        txtUid.setText("UID: " + uid);
        txtUid.setTextColor(0xFFE0E0E0);
        txtUid.setTextSize(12);
        txtUid.setPadding(0, 8, 0, 0);

        TextView txtDate = new TextView(this);
        txtDate.setText("Registered: " + registeredDate);
        txtDate.setTextColor(0xFFE0E0E0);
        txtDate.setTextSize(13);
        txtDate.setPadding(0, 6, 0, 12);

        LinearLayout buttonRow = new LinearLayout(this);
        buttonRow.setOrientation(LinearLayout.HORIZONTAL);

        Button btnEdit = new Button(this);
        btnEdit.setText("Edit");
        btnEdit.setTextColor(0xFFFFFFFF);
        btnEdit.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xFF713B70)
        );

        Button btnDelete = new Button(this);
        btnDelete.setText("Delete");
        btnDelete.setTextColor(0xFFFFFFFF);
        btnDelete.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xFFB83A50)
        );

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        buttonParams.setMargins(4, 0, 4, 0);

        buttonRow.addView(btnEdit, buttonParams);
        buttonRow.addView(btnDelete, buttonParams);

        card.addView(txtName);
        card.addView(txtEmail);
        card.addView(txtUid);
        card.addView(txtDate);
        card.addView(buttonRow);

        btnEdit.setOnClickListener(v ->
                showEditDialog(uid, customerName, txtName)
        );

        btnDelete.setOnClickListener(v ->
                confirmDelete(uid, email)
        );

        watcherListContainer.addView(card);
    }

    private void showEditDialog(
            String uid,
            String currentName,
            TextView txtName
    ) {

        EditText input = new EditText(this);
        input.setHint("Enter customer name");
        input.setText(currentName.equals("Not set") ? "" : currentName);
        input.setSingleLine(true);
        input.setPadding(30, 20, 30, 20);

        new AlertDialog.Builder(this)
                .setTitle("Edit Customer")
                .setMessage("Update customer name:")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {

                    String newName = input.getText().toString().trim();

                    if (newName.isEmpty()) {
                        Toast.makeText(
                                this,
                                "Customer name cannot be empty.",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    db.collection("users")
                            .document(uid)
                            .update("customerName", newName)
                            .addOnSuccessListener(unused -> {

                                txtName.setText(newName);

                                Toast.makeText(
                                        this,
                                        "Customer updated successfully.",
                                        Toast.LENGTH_SHORT
                                ).show();

                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(
                                            this,
                                            "Update failed: " + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show()
                            );
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDelete(String uid, String email) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Customer")
                .setMessage(
                        "Are you sure you want to delete this customer?\n\n"
                                + email
                                + "\n\nThis removes the Firestore customer record."
                )
                .setPositiveButton("Delete", (dialog, which) -> {

                    db.collection("users")
                            .document(uid)
                            .delete()
                            .addOnSuccessListener(unused -> {

                                Toast.makeText(
                                        this,
                                        "Customer record deleted.",
                                        Toast.LENGTH_SHORT
                                ).show();

                                loadWatchers();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(
                                            this,
                                            "Delete failed: " + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show()
                            );
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
