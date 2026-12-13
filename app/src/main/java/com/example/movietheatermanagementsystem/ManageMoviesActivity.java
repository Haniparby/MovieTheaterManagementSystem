package com.example.movietheatermanagementsystem;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ManageMoviesActivity extends AppCompatActivity {

    private FirebaseFirestore db;

    private EditText edtTitle, edtGenre, edtDuration;
    private EditText edtPrice, edtDescription, edtPoster;

    private Spinner spnStatus;

    private Button btnAdd, btnUpdate, btnDelete, btnClear;
    private Button btnBack;

    private LinearLayout movieListContainer;

    private String selectedMovieId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_movies);

        db = FirebaseFirestore.getInstance();

        btnBack = findViewById(R.id.btnBackDashboard);

        edtTitle = findViewById(R.id.edtTitle);
        edtGenre = findViewById(R.id.edtGenre);
        edtDuration = findViewById(R.id.edtDuration);
        edtPrice = findViewById(R.id.edtPrice);
        edtDescription = findViewById(R.id.edtDescription);
        edtPoster = findViewById(R.id.edtPoster);

        spnStatus = findViewById(R.id.spnStatus);

        btnAdd = findViewById(R.id.btnAdd);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnClear = findViewById(R.id.btnClear);

        movieListContainer = findViewById(R.id.movieListContainer);

        btnBack.setOnClickListener(v -> finish());

        setupStatusSpinner();

        btnAdd.setOnClickListener(v -> addMovie());
        btnUpdate.setOnClickListener(v -> updateMovie());
        btnDelete.setOnClickListener(v -> deleteMovie());
        btnClear.setOnClickListener(v -> clearForm());

        loadMovies();
    }

    private void setupStatusSpinner() {
        String[] statuses = {"Now Showing", "Coming Soon"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statuses
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spnStatus.setAdapter(adapter);
    }

    private Map<String, Object> getMovieData() {

        String title = edtTitle.getText().toString().trim();
        String genre = edtGenre.getText().toString().trim();
        String durationText = edtDuration.getText().toString().trim();
        String priceText = edtPrice.getText().toString().trim();

        String description = edtDescription.getText().toString().trim();
        String poster = edtPoster.getText().toString().trim();

        if (title.isEmpty() || genre.isEmpty()
                || durationText.isEmpty() || priceText.isEmpty()) {

            showMessage("Please complete all required fields");
            return null;
        }

        int duration;
        double price;

        try {
            duration = Integer.parseInt(durationText);
            price = Double.parseDouble(priceText);

            if (duration <= 0 || price <= 0) {
                showMessage("Duration and price must be greater than zero");
                return null;
            }

        } catch (NumberFormatException e) {
            showMessage("Invalid duration or price");
            return null;
        }

        Map<String, Object> movie = new HashMap<>();

        movie.put("title", title);
        movie.put("genre", genre);
        movie.put("duration", duration);
        movie.put("price", price);
        movie.put("description", description);
        movie.put("poster", poster);
        movie.put("status", spnStatus.getSelectedItem().toString());

        return movie;
    }

    private void addMovie() {

        Map<String, Object> movie = getMovieData();

        if (movie == null) return;

        db.collection("movies")
                .add(movie)
                .addOnSuccessListener(documentReference -> {
                    showMessage("Movie added successfully");
                    clearForm();
                    loadMovies();
                })
                .addOnFailureListener(e ->
                        showMessage("Failed: " + e.getMessage())
                );
    }

    private void loadMovies() {

        db.collection("movies")
                .get()
                .addOnSuccessListener(snapshot -> {

                    movieListContainer.removeAllViews();

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {

                        String title = doc.getString("title");
                        String genre = doc.getString("genre");
                        String status = doc.getString("status");

                        TextView item = new TextView(this);

                        item.setText(
                                "🎬 " + title
                                        + "\nGenre: " + genre
                                        + "\nStatus: " + status
                                        + "\n\nTap to edit"
                        );

                        item.setTextColor(0xFFFFFFFF);
                        item.setTextSize(15);
                        item.setPadding(24, 24, 24, 24);
                        item.setBackgroundColor(0x55FFFFFF);

                        LinearLayout.LayoutParams params =
                                new LinearLayout.LayoutParams(
                                        LinearLayout.LayoutParams.MATCH_PARENT,
                                        LinearLayout.LayoutParams.WRAP_CONTENT
                                );

                        params.setMargins(0, 0, 0, 16);
                        item.setLayoutParams(params);

                        item.setOnClickListener(v -> selectMovie(doc));

                        movieListContainer.addView(item);
                    }

                    if (snapshot.isEmpty()) {
                        TextView empty = new TextView(this);
                        empty.setText("No movies available.");
                        empty.setTextColor(0xFFFFFFFF);
                        movieListContainer.addView(empty);
                    }
                })
                .addOnFailureListener(e ->
                        showMessage("Failed to load movies: " + e.getMessage())
                );
    }

    private void selectMovie(DocumentSnapshot doc) {

        selectedMovieId = doc.getId();

        edtTitle.setText(doc.getString("title"));
        edtGenre.setText(doc.getString("genre"));

        Object duration = doc.get("duration");
        Object price = doc.get("price");

        edtDuration.setText(duration == null ? "" : String.valueOf(duration));
        edtPrice.setText(price == null ? "" : String.valueOf(price));

        edtDescription.setText(doc.getString("description"));
        edtPoster.setText(doc.getString("poster"));

        String status = doc.getString("status");

        if ("Coming Soon".equals(status)) {
            spnStatus.setSelection(1);
        } else {
            spnStatus.setSelection(0);
        }

        showMessage("Movie selected");
    }

    private void updateMovie() {

        if (selectedMovieId == null) {
            showMessage("Select a movie first");
            return;
        }

        Map<String, Object> movie = getMovieData();

        if (movie == null) return;

        db.collection("movies")
                .document(selectedMovieId)
                .update(movie)
                .addOnSuccessListener(unused -> {
                    showMessage("Movie updated successfully");
                    clearForm();
                    loadMovies();
                })
                .addOnFailureListener(e ->
                        showMessage("Failed: " + e.getMessage())
                );
    }

    private void deleteMovie() {

        if (selectedMovieId == null) {
            showMessage("Select a movie first");
            return;
        }

        db.collection("movies")
                .document(selectedMovieId)
                .delete()
                .addOnSuccessListener(unused -> {
                    showMessage("Movie deleted successfully");
                    clearForm();
                    loadMovies();
                })
                .addOnFailureListener(e ->
                        showMessage("Failed: " + e.getMessage())
                );
    }

    private void clearForm() {

        selectedMovieId = null;

        edtTitle.setText("");
        edtGenre.setText("");
        edtDuration.setText("");
        edtPrice.setText("");
        edtDescription.setText("");
        edtPoster.setText("");

        spnStatus.setSelection(0);
    }

    private void showMessage(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}
