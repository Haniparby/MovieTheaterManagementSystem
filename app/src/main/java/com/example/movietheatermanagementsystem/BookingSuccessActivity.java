package com.example.movietheatermanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class BookingSuccessActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_success);

        TextView txtBookingId = findViewById(R.id.txtSuccessBookingId);

        Button btnMyBookings = findViewById(R.id.btnViewMyBookings);
        Button btnHome = findViewById(R.id.btnBackHome);

        String bookingId = getIntent().getStringExtra("bookingId");

        txtBookingId.setText("Booking ID:\n" +
                (bookingId == null ? "-" : bookingId));

        btnMyBookings.setOnClickListener(v -> {
            Intent intent = new Intent(this, MyBookingsActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(this, CustomerDashboardActivity.class);
            intent.setFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
            );
            startActivity(intent);
            finish();
        });
    }
}
