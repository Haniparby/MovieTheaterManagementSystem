package com.example.movietheatermanagementsystem;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Locale;

public class ChooseSeatsActivity extends AppCompatActivity {

    private FirebaseFirestore db;

    private LinearLayout seatContainer;
    private TextView txtMovie;
    private TextView txtSchedule;
    private TextView txtSelectedSeats;
    private TextView txtPrice;

    private Button btnContinue;

    private String scheduleId;
    private String movieId;
    private String movieTitle;
    private String scheduleDate;
    private String scheduleTime;
    private String studio;

    private double schedulePrice;

    private final ArrayList<DocumentSnapshot> availableSeats =
            new ArrayList<>();

    private final ArrayList<String> selectedSeatIds =
            new ArrayList<>();

    private final ArrayList<String> selectedSeatNumbers =
            new ArrayList<>();

    private int seatCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choose_seats);

        db = FirebaseFirestore.getInstance();

        seatContainer = findViewById(R.id.seatContainer);
        txtMovie = findViewById(R.id.txtSeatMovie);
        txtSchedule = findViewById(R.id.txtSeatSchedule);
        txtSelectedSeats = findViewById(R.id.txtSelectedSeats);
        txtPrice = findViewById(R.id.txtSeatPrice);

        btnContinue = findViewById(R.id.btnContinueBooking);

        Button btnBack = findViewById(R.id.btnBackSchedule);

        scheduleId = getIntent().getStringExtra("scheduleId");
        movieId = getIntent().getStringExtra("movieId");
        movieTitle = getIntent().getStringExtra("movieTitle");
        scheduleDate = getIntent().getStringExtra("scheduleDate");
        scheduleTime = getIntent().getStringExtra("scheduleTime");
        studio = getIntent().getStringExtra("studio");
        schedulePrice = getIntent().getDoubleExtra("schedulePrice", 0);

        txtMovie.setText(movieTitle == null ? "Movie" : movieTitle);

        txtSchedule.setText(
                "Date: " + safeText(scheduleDate) +
                        "\nTime: " + safeText(scheduleTime) +
                        "\nStudio: " + safeText(studio)
        );

        updateSelectionSummary();

        btnBack.setOnClickListener(v -> finish());

        btnContinue.setEnabled(false);
        btnContinue.setOnClickListener(v -> continueToBooking());

        loadSeats();
    }

    private void loadSeats() {

        seatContainer.removeAllViews();

        db.collection("seats")
                .whereEqualTo("scheduleId", scheduleId)
                .get()
                .addOnSuccessListener(snapshot -> {

                    availableSeats.clear();
                    seatContainer.removeAllViews();

                    if (snapshot.isEmpty()) {
                        TextView empty = new TextView(this);
                        empty.setText("No seats have been configured for this schedule.");
                        empty.setTextColor(0xFFFFFFFF);
                        empty.setTextSize(15);
                        empty.setGravity(Gravity.CENTER);
                        empty.setPadding(20, 30, 20, 30);

                        seatContainer.addView(empty);
                        btnContinue.setEnabled(false);
                        return;
                    }

                    ArrayList<DocumentSnapshot> sortedSeats =
                            new ArrayList<>(snapshot.getDocuments());

                    sortedSeats.sort((a, b) -> {
                        String first = a.getString("seatNumber");
                        String second = b.getString("seatNumber");

                        return safeText(first).compareToIgnoreCase(
                                safeText(second)
                        );
                    });

                    for (DocumentSnapshot doc : sortedSeats) {

                        String status = doc.getString("status");

                        if (status == null) {
                            status = "Available";
                        }

                        if (status.equalsIgnoreCase("Available")) {
                            availableSeats.add(doc);
                        }
                    }

                    if (availableSeats.isEmpty()) {
                        TextView empty = new TextView(this);
                        empty.setText("Sorry, all seats are currently unavailable.");
                        empty.setTextColor(0xFFFFFFFF);
                        empty.setGravity(Gravity.CENTER);
                        empty.setPadding(20, 30, 20, 30);

                        seatContainer.addView(empty);
                        btnContinue.setEnabled(false);
                        return;
                    }

                    displaySeats(sortedSeats);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Failed to load seats: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    private void displaySeats(ArrayList<DocumentSnapshot> seats) {

        LinearLayout row = null;
        int columnCount = 0;

        for (DocumentSnapshot doc : seats) {

            String seatNumber = doc.getString("seatNumber");
            String status = doc.getString("status");

            if (seatNumber == null) {
                continue;
            }

            if (columnCount % 4 == 0) {

                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER);

                LinearLayout.LayoutParams rowParams =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );

                rowParams.setMargins(0, 0, 0, 10);
                seatContainer.addView(row, rowParams);
            }

            Button seatButton = new Button(this);
            seatButton.setText(seatNumber);
            seatButton.setTextSize(11);
            seatButton.setAllCaps(false);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            0,
                            55,
                            1
                    );

            params.setMargins(4, 3, 4, 3);
            seatButton.setLayoutParams(params);

            boolean isAvailable =
                    status != null && status.equalsIgnoreCase("Available");

            if (isAvailable) {
                seatButton.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(0xFF4CAF50)
                );
                seatButton.setTextColor(0xFFFFFFFF);

                seatButton.setOnClickListener(v ->
                        toggleSeat(doc, seatButton)
                );

            } else {
                seatButton.setEnabled(false);
                seatButton.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(0xFF777777)
                );
                seatButton.setTextColor(0xFFFFFFFF);
            }

            row.addView(seatButton);
            columnCount++;
        }

        btnContinue.setEnabled(!selectedSeatIds.isEmpty());
    }

    private void toggleSeat(DocumentSnapshot doc, Button button) {

        String seatId = doc.getId();
        String seatNumber = doc.getString("seatNumber");

        if (selectedSeatIds.contains(seatId)) {

            selectedSeatIds.remove(seatId);
            selectedSeatNumbers.remove(seatNumber);

            button.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(0xFF4CAF50)
            );

        } else {

            selectedSeatIds.add(seatId);
            selectedSeatNumbers.add(seatNumber);

            button.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(0xFFFF9800)
            );
        }

        updateSelectionSummary();
        btnContinue.setEnabled(!selectedSeatIds.isEmpty());
    }

    private void updateSelectionSummary() {

        seatCount = selectedSeatIds.size();

        txtSelectedSeats.setText(
                "Selected Seats: " +
                        (selectedSeatNumbers.isEmpty()
                                ? "None"
                                : android.text.TextUtils.join(", ", selectedSeatNumbers))
        );

        double total = seatCount * schedulePrice;

        txtPrice.setText(
                "Total Price: Rp " +
                        String.format(Locale.getDefault(), "%,.0f", total)
        );
    }

    private void continueToBooking() {

        if (selectedSeatIds.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please select at least one seat.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Intent intent = new Intent(
                ChooseSeatsActivity.this,
                BookingActivity.class
        );

        intent.putExtra("scheduleId", scheduleId);
        intent.putExtra("movieId", movieId);
        intent.putExtra("movieTitle", movieTitle);
        intent.putExtra("scheduleDate", scheduleDate);
        intent.putExtra("scheduleTime", scheduleTime);
        intent.putExtra("studio", studio);
        intent.putExtra("schedulePrice", schedulePrice);
        intent.putStringArrayListExtra("selectedSeatIds", selectedSeatIds);
        intent.putStringArrayListExtra("selectedSeatNumbers", selectedSeatNumbers);

        startActivity(intent);
    }

    private String safeText(String value) {
        return value == null || value.trim().isEmpty()
                ? "-"
                : value;
    }
}
