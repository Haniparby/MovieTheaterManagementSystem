package com.example.movietheatermanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Locale;

public class ChooseScheduleActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private Spinner spnSchedules;
    private TextView txtMovieTitle;
    private Button btnContinue;

    private final ArrayList<DocumentSnapshot> scheduleDocuments =
            new ArrayList<>();

    private final ArrayList<String> scheduleLabels =
            new ArrayList<>();

    private String movieId;
    private String movieTitle;
    private double moviePrice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choose_schedule);

        db = FirebaseFirestore.getInstance();

        movieId = getIntent().getStringExtra("movieId");
        movieTitle = getIntent().getStringExtra("movieTitle");
        moviePrice = getIntent().getDoubleExtra("moviePrice", 0);

        txtMovieTitle = findViewById(R.id.txtScheduleMovieTitle);
        spnSchedules = findViewById(R.id.spnSchedules);
        btnContinue = findViewById(R.id.btnContinueSeats);

        Button btnBack = findViewById(R.id.btnBackDetails);

        txtMovieTitle.setText(
                movieTitle == null ? "Movie" : movieTitle
        );

        btnBack.setOnClickListener(v -> finish());

        btnContinue.setEnabled(false);

        btnContinue.setOnClickListener(v -> continueToSeats());

        loadSchedules();
    }

    private void loadSchedules() {

        db.collection("schedules")
                .whereEqualTo("movieId", movieId)
                .get()
                .addOnSuccessListener(snapshot -> {

                    scheduleDocuments.clear();
                    scheduleLabels.clear();

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {

                        String date = doc.getString("date");
                        String time = doc.getString("time");
                        String studio = doc.getString("studio");

                        Object priceValue = doc.get("price");
                        double price = moviePrice;

                        if (priceValue instanceof Number) {
                            price = ((Number) priceValue).doubleValue();
                        } else if (priceValue instanceof String) {
                            try {
                                price = Double.parseDouble((String) priceValue);
                            } catch (NumberFormatException ignored) {
                            }
                        }

                        String label =
                                "Date: " + safeText(date) +
                                        " | Time: " + safeText(time) +
                                        " | Studio: " + safeText(studio) +
                                        " | Price: Rp " +
                                        String.format(Locale.getDefault(), "%,.0f", price);

                        scheduleDocuments.add(doc);
                        scheduleLabels.add(label);
                    }

                    if (scheduleLabels.isEmpty()) {
                        scheduleLabels.add("No schedules available");
                        btnContinue.setEnabled(false);
                        Toast.makeText(
                                this,
                                "No schedules found for this movie.",
                                Toast.LENGTH_LONG
                        ).show();
                    } else {
                        btnContinue.setEnabled(true);
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_spinner_item,
                            scheduleLabels
                    );

                    adapter.setDropDownViewResource(
                            android.R.layout.simple_spinner_dropdown_item
                    );

                    spnSchedules.setAdapter(adapter);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Failed to load schedules: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    private void continueToSeats() {

        int position = spnSchedules.getSelectedItemPosition();

        if (position < 0 || position >= scheduleDocuments.size()) {
            Toast.makeText(
                    this,
                    "Please select a valid schedule.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        DocumentSnapshot selected = scheduleDocuments.get(position);

        Intent intent = new Intent(
                ChooseScheduleActivity.this,
                ChooseSeatsActivity.class
        );

        intent.putExtra("scheduleId", selected.getId());
        intent.putExtra("movieId", movieId);
        intent.putExtra("movieTitle", movieTitle);
        intent.putExtra("scheduleDate", selected.getString("date"));
        intent.putExtra("scheduleTime", selected.getString("time"));
        intent.putExtra("studio", selected.getString("studio"));

        Object priceValue = selected.get("price");
        double price = moviePrice;

        if (priceValue instanceof Number) {
            price = ((Number) priceValue).doubleValue();
        } else if (priceValue instanceof String) {
            try {
                price = Double.parseDouble((String) priceValue);
            } catch (NumberFormatException ignored) {
            }
        }

        intent.putExtra("schedulePrice", price);

        startActivity(intent);
    }

    private String safeText(String value) {
        return value == null || value.trim().isEmpty()
                ? "-"
                : value;
    }
}
