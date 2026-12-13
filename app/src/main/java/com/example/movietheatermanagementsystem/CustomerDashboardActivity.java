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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Locale;

public class CustomerDashboardActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private LinearLayout movieListContainer;
    private TextView txtCustomerEmail;
    private TextView txtMovieCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_dashboard);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        movieListContainer = findViewById(R.id.movieListContainer);
        txtCustomerEmail = findViewById(R.id.txtCustomerEmail);
        txtMovieCount = findViewById(R.id.txtMovieCount);

        Button btnRefresh = findViewById(R.id.btnRefreshMovies);
        Button btnLogout = findViewById(R.id.btnLogout);
        Button btnMyBookings = findViewById(R.id.btnMyBookings);

        if (auth.getCurrentUser() != null) {
            txtCustomerEmail.setText(auth.getCurrentUser().getEmail());
        }

        btnRefresh.setOnClickListener(v -> loadMovies());
        btnLogout.setOnClickListener(v -> logout());

        btnMyBookings.setOnClickListener(v ->
                startActivity(new Intent(this, MyBookingsActivity.class)));

        loadMovies();
    }

    private void loadMovies() {

        movieListContainer.removeAllViews();
        txtMovieCount.setText("Loading movies...");

        db.collection("movies")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    movieListContainer.removeAllViews();
                    int total = 0;

                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {

                        String status = doc.getString("status");

                        if (status == null ||
                                (!status.equalsIgnoreCase("Now Showing")
                                        && !status.equalsIgnoreCase("Coming Soon"))) {
                            continue;
                        }

                        String title = doc.getString("title");
                        String genre = doc.getString("genre");
                        String description = doc.getString("description");
                        String poster = doc.getString("poster");

                        Object durationValue = doc.get("duration");
                        Object priceValue = doc.get("price");

                        int duration = durationValue instanceof Number
                                ? ((Number) durationValue).intValue() : 0;

                        double price = 0;

                        if (priceValue instanceof Number) {
                            price = ((Number) priceValue).doubleValue();
                        } else if (priceValue instanceof String) {
                            try {
                                price = Double.parseDouble((String) priceValue);
                            } catch (NumberFormatException ignored) {
                            }
                        }

                        addMovieCard(
                                doc.getId(),
                                title == null ? "Untitled Movie" : title,
                                genre == null ? "Unknown Genre" : genre,
                                duration,
                                price,
                                status,
                                description == null ? "" : description,
                                poster == null ? "" : poster
                        );

                        total++;
                    }

                    txtMovieCount.setText("Available Movies: " + total);

                    if (total == 0) {
                        TextView empty = new TextView(this);
                        empty.setText("No movies available right now.");
                        empty.setTextColor(0xFFFFFFFF);
                        empty.setTextSize(16);
                        empty.setGravity(Gravity.CENTER);
                        empty.setPadding(16, 30, 16, 30);
                        movieListContainer.addView(empty);
                    }
                })
                .addOnFailureListener(e -> {
                    txtMovieCount.setText("Failed to load movies.");

                    Toast.makeText(
                            this,
                            e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void addMovieCard(
            String movieId,
            String title,
            String genre,
            int duration,
            double price,
            String status,
            String description,
            String poster
    ) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(20, 18, 20, 18);
        card.setBackgroundColor(0x55FFFFFF);
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, 18);
        card.setLayoutParams(params);

        TextView txtTitle = new TextView(this);
        txtTitle.setText(title);
        txtTitle.setTextColor(0xFFFFFFFF);
        txtTitle.setTextSize(21);
        txtTitle.setTypeface(null, Typeface.BOLD);

        TextView txtGenre = createInfoText("Genre: " + genre);
        TextView txtDuration = createInfoText("Duration: " + duration + " minutes");

        TextView txtPrice = createInfoText(
                "Ticket Price: Rp " +
                        String.format(Locale.getDefault(), "%,.0f", price)
        );

        TextView txtStatus = createInfoText("Status: " + status);
        txtStatus.setTypeface(null, Typeface.BOLD);
        txtStatus.setTextColor(
                status.equalsIgnoreCase("Now Showing")
                        ? 0xFF90EE90 : 0xFFFFD180
        );

        TextView txtDetails = createInfoText("Tap to view movie details");

        card.addView(txtTitle);
        card.addView(txtGenre);
        card.addView(txtDuration);
        card.addView(txtPrice);
        card.addView(txtStatus);
        card.addView(txtDetails);

        card.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this,
                    MovieDetailsActivity.class
            );

            intent.putExtra("movieId", movieId);
            intent.putExtra("title", title);
            intent.putExtra("genre", genre);
            intent.putExtra("duration", duration);
            intent.putExtra("price", price);
            intent.putExtra("status", status);
            intent.putExtra("description", description);
            intent.putExtra("poster", poster);

            startActivity(intent);
        });

        movieListContainer.addView(card);
    }

    private TextView createInfoText(String value) {

        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(0xFFEAEAEA);
        text.setTextSize(14);
        text.setPadding(0, 7, 0, 0);

        return text;
    }

    private void logout() {

        auth.signOut();

        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
