package com.example.movietheatermanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

public class PaymentActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private String scheduleId, movieId, movieTitle;
    private String scheduleDate, scheduleTime, studio;

    private double schedulePrice, totalPrice;

    private ArrayList<String> seatIds;
    private ArrayList<String> seatNumbers;

    private RadioGroup rgPayment;
    private Button btnPay;
    private TextView txtPaymentTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        TextView txtPaymentMovie = findViewById(R.id.txtPaymentMovie);
        txtPaymentTotal = findViewById(R.id.txtPaymentTotal);

        rgPayment = findViewById(R.id.rgPaymentMethod);
        btnPay = findViewById(R.id.btnPayNow);

        Button btnBack = findViewById(R.id.btnBackBooking);

        scheduleId = getIntent().getStringExtra("scheduleId");
        movieId = getIntent().getStringExtra("movieId");
        movieTitle = getIntent().getStringExtra("movieTitle");
        scheduleDate = getIntent().getStringExtra("scheduleDate");
        scheduleTime = getIntent().getStringExtra("scheduleTime");
        studio = getIntent().getStringExtra("studio");

        schedulePrice = getIntent().getDoubleExtra("schedulePrice", 0);
        totalPrice = getIntent().getDoubleExtra("totalPrice", 0);

        seatIds = getIntent().getStringArrayListExtra("selectedSeatIds");
        seatNumbers = getIntent().getStringArrayListExtra("selectedSeatNumbers");

        if (seatIds == null) seatIds = new ArrayList<>();
        if (seatNumbers == null) seatNumbers = new ArrayList<>();

        txtPaymentMovie.setText(
                (movieTitle == null ? "Movie" : movieTitle) +
                        "\nSeats: " + android.text.TextUtils.join(", ", seatNumbers)
        );

        txtPaymentTotal.setText(
                "Total Payment: Rp " +
                        String.format(Locale.getDefault(), "%,.0f", totalPrice)
        );

        btnBack.setOnClickListener(v -> finish());

        btnPay.setOnClickListener(v -> processPayment());
    }

    private void processPayment() {

        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Please login again.", Toast.LENGTH_LONG).show();
            return;
        }

        if (seatIds.isEmpty() || seatIds.size() != seatNumbers.size()) {
            Toast.makeText(this, "Invalid seat selection.", Toast.LENGTH_LONG).show();
            return;
        }

        int selectedPaymentId = rgPayment.getCheckedRadioButtonId();

        if (selectedPaymentId == -1) {
            Toast.makeText(this, "Please select a payment method.", Toast.LENGTH_SHORT).show();
            return;
        }

        String paymentMethod;

        if (selectedPaymentId == R.id.rbCash) {
            paymentMethod = "Cash";
        } else if (selectedPaymentId == R.id.rbEWallet) {
            paymentMethod = "E-Wallet";
        } else {
            paymentMethod = "Bank Transfer";
        }

        btnPay.setEnabled(false);
        btnPay.setText("Processing...");

        String uid = auth.getCurrentUser().getUid();
        String email = auth.getCurrentUser().getEmail();

        DocumentReference bookingRef = db.collection("bookings").document();

        ArrayList<DocumentReference> seatReferences = new ArrayList<>();

        for (String seatId : seatIds) {
            seatReferences.add(db.collection("seats").document(seatId));
        }

        db.runTransaction(transaction -> {

            // Read all seats first.
            for (DocumentReference seatRef : seatReferences) {
                com.google.firebase.firestore.DocumentSnapshot seatDoc =
                        transaction.get(seatRef);

                if (!seatDoc.exists()) {
                    throw new IllegalStateException("A selected seat no longer exists.");
                }

                String status = seatDoc.getString("status");

                if (status == null || !status.equalsIgnoreCase("Available")) {
                    throw new IllegalStateException(
                            "Seat " + seatDoc.getString("seatNumber") +
                                    " is no longer available. Please choose again."
                    );
                }
            }

            // Prepare booking data.
            Map<String, Object> booking = new HashMap<>();
            booking.put("bookingId", bookingRef.getId());
            booking.put("customerId", uid);
            booking.put("customerEmail", email == null ? "" : email);
            booking.put("movieId", movieId);
            booking.put("movieTitle", movieTitle);
            booking.put("scheduleId", scheduleId);
            booking.put("scheduleDate", scheduleDate);
            booking.put("scheduleTime", scheduleTime);
            booking.put("studio", studio);
            booking.put("seatIds", new ArrayList<>(seatIds));
            booking.put("seatNumbers", new ArrayList<>(seatNumbers));
            booking.put("quantity", seatIds.size());
            booking.put("pricePerSeat", schedulePrice);
            booking.put("totalPrice", totalPrice);
            booking.put("paymentMethod", paymentMethod);
            booking.put("paymentStatus", "Paid");
            booking.put("bookingStatus", "Confirmed");
            booking.put("createdAt", Timestamp.now());

            // Write booking and update all selected seats.
            transaction.set(bookingRef, booking);

            for (DocumentReference seatRef : seatReferences) {
                transaction.update(seatRef, "status", "Booked");
                transaction.update(seatRef, "bookingId", bookingRef.getId());
            }

            return bookingRef.getId();

        }).addOnSuccessListener(bookingId -> {

            Toast.makeText(
                    this,
                    "Payment successful!",
                    Toast.LENGTH_LONG
            ).show();

            Intent intent = new Intent(this, BookingSuccessActivity.class);
            intent.putExtra("bookingId", bookingId);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();

        }).addOnFailureListener(e -> {

            btnPay.setEnabled(true);
            btnPay.setText("Pay Now");

            Toast.makeText(
                    this,
                    "Payment failed: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        });
    }
}
