package com.example.movietheatermanagementsystem;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;

public class MyBookingsActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private LinearLayout bookingContainer;
    private TextView txtBookingCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bookings);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        bookingContainer = findViewById(R.id.bookingListContainer);
        txtBookingCount = findViewById(R.id.txtBookingCount);

        Button btnBack = findViewById(R.id.btnBackCustomer);
        Button btnRefresh = findViewById(R.id.btnRefreshBookings);

        btnBack.setOnClickListener(v -> finish());
        btnRefresh.setOnClickListener(v -> loadBookings());

        loadBookings();
    }

    private void loadBookings() {

        if (auth.getCurrentUser() == null) {
            finish();
            return;
        }

        bookingContainer.removeAllViews();
        txtBookingCount.setText("Loading bookings...");

        String uid = auth.getCurrentUser().getUid();

        db.collection("bookings")
                .whereEqualTo("customerId", uid)
                .get()
                .addOnSuccessListener(snapshot -> {

                    bookingContainer.removeAllViews();

                    ArrayList<DocumentSnapshot> documents =
                            new ArrayList<>(snapshot.getDocuments());

                    Collections.sort(documents, (a, b) -> {
                        Timestamp first = a.getTimestamp("createdAt");
                        Timestamp second = b.getTimestamp("createdAt");

                        long firstTime = first == null ? 0 : first.toDate().getTime();
                        long secondTime = second == null ? 0 : second.toDate().getTime();

                        return Long.compare(secondTime, firstTime);
                    });

                    txtBookingCount.setText(
                            "Total Bookings: " + documents.size()
                    );

                    if (documents.isEmpty()) {
                        TextView empty = new TextView(this);
                        empty.setText("You haven't made any bookings yet.");
                        empty.setTextColor(0xFFFFFFFF);
                        empty.setTextSize(16);
                        empty.setGravity(Gravity.CENTER);
                        empty.setPadding(20, 35, 20, 35);

                        bookingContainer.addView(empty);
                        return;
                    }

                    for (DocumentSnapshot doc : documents) {
                        addBookingCard(doc);
                    }
                })
                .addOnFailureListener(e -> {
                    txtBookingCount.setText("Failed to load bookings.");

                    Toast.makeText(
                            this,
                            e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void addBookingCard(DocumentSnapshot doc) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 18, 18, 18);
        card.setBackgroundColor(0x55FFFFFF);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, 16);
        card.setLayoutParams(params);

        String movie = doc.getString("movieTitle");
        String date = doc.getString("scheduleDate");
        String time = doc.getString("scheduleTime");
        String studio = doc.getString("studio");
        String payment = doc.getString("paymentMethod");
        String paymentStatus = doc.getString("paymentStatus");
        String bookingStatus = doc.getString("bookingStatus");

        ArrayList<String> seats =
                (ArrayList<String>) doc.get("seatNumbers");

        String seatText = seats == null
                ? "-"
                : android.text.TextUtils.join(", ", seats);

        Object totalValue = doc.get("totalPrice");
        double total = totalValue instanceof Number
                ? ((Number) totalValue).doubleValue()
                : 0;

        String bookingId = doc.getId();

        TextView title = createText(safe(movie), 19, true);
        TextView id = createText("Booking ID: " + bookingId, 11, false);
        TextView schedule = createText(
                "Date: " + safe(date) +
                        "\nTime: " + safe(time) +
                        "\nStudio: " + safe(studio), 14, false
        );

        TextView seatTextView = createText("Seats: " + seatText, 14, false);

        TextView price = createText(
                "Total: Rp " + String.format(Locale.getDefault(), "%,.0f", total),
                16, true
        );

        TextView status = createText(
                "Booking: " + safe(bookingStatus) +
                        " | Payment: " + safe(paymentStatus),
                13, true
        );

        TextView method = createText(
                "Payment Method: " + safe(payment),
                13, false
        );

        Timestamp timestamp = doc.getTimestamp("createdAt");

        String created = "Unknown";

        if (timestamp != null) {
            Date dateValue = timestamp.toDate();

            created = new SimpleDateFormat(
                    "dd MMM yyyy, HH:mm",
                    Locale.getDefault()
            ).format(dateValue);
        }

        TextView dateCreated = createText("Booked on: " + created, 12, false);

        card.addView(title);
        card.addView(id);
        card.addView(schedule);
        card.addView(seatTextView);
        card.addView(price);
        card.addView(status);
        card.addView(method);
        card.addView(dateCreated);

        bookingContainer.addView(card);
    }

    private TextView createText(String value, int size, boolean bold) {

        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(0xFFFFFFFF);
        text.setTextSize(size);
        text.setPadding(0, 5, 0, 5);

        if (bold) {
            text.setTypeface(null, android.graphics.Typeface.BOLD);
        }

        return text;
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "-" : value;
    }
}
