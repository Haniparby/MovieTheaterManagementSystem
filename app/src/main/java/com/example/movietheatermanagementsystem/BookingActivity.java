package com.example.movietheatermanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class BookingActivity extends AppCompatActivity {

    private String scheduleId, movieId, movieTitle;
    private String scheduleDate, scheduleTime, studio;
    private double schedulePrice;

    private ArrayList<String> selectedSeatIds;
    private ArrayList<String> selectedSeatNumbers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        TextView txtMovie = findViewById(R.id.txtBookingMovie);
        TextView txtSchedule = findViewById(R.id.txtBookingSchedule);
        TextView txtSeats = findViewById(R.id.txtBookingSeats);
        TextView txtQuantity = findViewById(R.id.txtBookingQuantity);
        TextView txtTotal = findViewById(R.id.txtBookingTotal);

        Button btnBack = findViewById(R.id.btnBackSeats);
        Button btnPayment = findViewById(R.id.btnProceedPayment);

        scheduleId = getIntent().getStringExtra("scheduleId");
        movieId = getIntent().getStringExtra("movieId");
        movieTitle = getIntent().getStringExtra("movieTitle");
        scheduleDate = getIntent().getStringExtra("scheduleDate");
        scheduleTime = getIntent().getStringExtra("scheduleTime");
        studio = getIntent().getStringExtra("studio");
        schedulePrice = getIntent().getDoubleExtra("schedulePrice", 0);

        selectedSeatIds = getIntent().getStringArrayListExtra("selectedSeatIds");
        selectedSeatNumbers = getIntent().getStringArrayListExtra("selectedSeatNumbers");

        if (selectedSeatIds == null) selectedSeatIds = new ArrayList<>();
        if (selectedSeatNumbers == null) selectedSeatNumbers = new ArrayList<>();

        int quantity = selectedSeatIds.size();
        double total = quantity * schedulePrice;

        txtMovie.setText(movieTitle == null ? "Movie" : movieTitle);

        txtSchedule.setText(
                "Date: " + safe(scheduleDate) +
                        "\nTime: " + safe(scheduleTime) +
                        "\nStudio: " + safe(studio)
        );

        txtSeats.setText(android.text.TextUtils.join(", ", selectedSeatNumbers));
        txtQuantity.setText("Number of Tickets: " + quantity);

        txtTotal.setText("Total: Rp " +
                String.format(Locale.getDefault(), "%,.0f", total));

        btnBack.setOnClickListener(v -> finish());

        btnPayment.setEnabled(quantity > 0);

        btnPayment.setOnClickListener(v -> {
            Intent intent = new Intent(this, PaymentActivity.class);

            intent.putExtra("scheduleId", scheduleId);
            intent.putExtra("movieId", movieId);
            intent.putExtra("movieTitle", movieTitle);
            intent.putExtra("scheduleDate", scheduleDate);
            intent.putExtra("scheduleTime", scheduleTime);
            intent.putExtra("studio", studio);
            intent.putExtra("schedulePrice", schedulePrice);
            intent.putExtra("totalPrice", total);

            intent.putStringArrayListExtra("selectedSeatIds", selectedSeatIds);
            intent.putStringArrayListExtra("selectedSeatNumbers", selectedSeatNumbers);

            startActivity(intent);
        });
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "-" : value;
    }
}
