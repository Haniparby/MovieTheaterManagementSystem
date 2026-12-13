package com.example.movietheatermanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MovieDetailsActivity extends AppCompatActivity {

    private String movieId;
    private String movieTitle;
    private double moviePrice;
    private String movieStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_details);

        TextView txtTitle = findViewById(R.id.txtDetailTitle);
        TextView txtGenre = findViewById(R.id.txtDetailGenre);
        TextView txtDuration = findViewById(R.id.txtDetailDuration);
        TextView txtPrice = findViewById(R.id.txtDetailPrice);
        TextView txtStatus = findViewById(R.id.txtDetailStatus);
        TextView txtDescription = findViewById(R.id.txtDetailDescription);
        TextView txtPoster = findViewById(R.id.txtDetailPoster);

        Button btnBack = findViewById(R.id.btnBackMovies);
        Button btnChooseSchedule = findViewById(R.id.btnChooseSchedule);

        movieId = getIntent().getStringExtra("movieId");
        movieTitle = getIntent().getStringExtra("title");
        moviePrice = getIntent().getDoubleExtra("price", 0);
        movieStatus = getIntent().getStringExtra("status");

        txtTitle.setText(safeText(movieTitle));
        txtGenre.setText("Genre: " + safeText(getIntent().getStringExtra("genre")));

        int duration = getIntent().getIntExtra("duration", 0);
        txtDuration.setText("Duration: " + duration + " minutes");

        txtPrice.setText("Ticket Price: Rp " +
                String.format(Locale.getDefault(), "%,.0f", moviePrice));

        txtStatus.setText("Status: " + safeText(movieStatus));

        String description = getIntent().getStringExtra("description");
        txtDescription.setText(
                description == null || description.trim().isEmpty()
                        ? "No description available."
                        : description
        );

        String poster = getIntent().getStringExtra("poster");
        txtPoster.setText(
                poster == null || poster.trim().isEmpty()
                        ? "No poster available."
                        : "Poster reference: " + poster
        );

        btnBack.setOnClickListener(v -> finish());

        if (movieStatus != null &&
                movieStatus.equalsIgnoreCase("Now Showing")) {

            btnChooseSchedule.setEnabled(true);
            btnChooseSchedule.setOnClickListener(v -> {
                Intent intent = new Intent(
                        MovieDetailsActivity.this,
                        ChooseScheduleActivity.class
                );

                intent.putExtra("movieId", movieId);
                intent.putExtra("movieTitle", movieTitle);
                intent.putExtra("moviePrice", moviePrice);

                startActivity(intent);
            });

        } else {
            btnChooseSchedule.setEnabled(false);
            btnChooseSchedule.setText("Coming Soon");
        }
    }

    private String safeText(String value) {
        return value == null || value.trim().isEmpty()
                ? "Not available"
                : value;
    }
}
