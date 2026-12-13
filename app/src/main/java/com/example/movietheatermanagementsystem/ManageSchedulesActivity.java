package com.example.movietheatermanagementsystem;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class ManageSchedulesActivity extends AppCompatActivity {

    private FirebaseFirestore db;

    private Spinner spnMovie;
    private EditText edtDate, edtTime, edtStudio, edtPrice;

    private LinearLayout scheduleListContainer;

    private Button btnAdd, btnUpdate, btnDelete, btnClear;
    private Button btnBack;

    private final ArrayList<String> movieNames = new ArrayList<>();
    private final ArrayList<String> movieIds = new ArrayList<>();

    private String selectedScheduleId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_schedules);

        db = FirebaseFirestore.getInstance();

        btnBack = findViewById(R.id.btnBackDashboard);

        spnMovie = findViewById(R.id.spnMovie);
        edtDate = findViewById(R.id.edtDate);
        edtTime = findViewById(R.id.edtTime);
        edtStudio = findViewById(R.id.edtStudio);
        edtPrice = findViewById(R.id.edtSchedulePrice);

        btnAdd = findViewById(R.id.btnAddSchedule);
        btnUpdate = findViewById(R.id.btnUpdateSchedule);
        btnDelete = findViewById(R.id.btnDeleteSchedule);
        btnClear = findViewById(R.id.btnClearSchedule);

        scheduleListContainer = findViewById(R.id.scheduleListContainer);

        btnBack.setOnClickListener(v -> finish());

        edtDate.setOnClickListener(v -> showDatePicker());
        edtTime.setOnClickListener(v -> showTimePicker());

        btnAdd.setOnClickListener(v -> addSchedule());
        btnUpdate.setOnClickListener(v -> updateSchedule());
        btnDelete.setOnClickListener(v -> deleteSchedule());
        btnClear.setOnClickListener(v -> clearForm());

        loadMovies();
    }

    private void loadMovies() {

        db.collection("movies")
                .get()
                .addOnSuccessListener(snapshot -> {

                    movieNames.clear();
                    movieIds.clear();

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        movieNames.add(doc.getString("title"));
                        movieIds.add(doc.getId());
                    }

                    if (movieNames.isEmpty()) {
                        movieNames.add("No movies available");
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_spinner_item,
                            movieNames
                    );

                    adapter.setDropDownViewResource(
                            android.R.layout.simple_spinner_dropdown_item
                    );

                    spnMovie.setAdapter(adapter);

                    loadSchedules();
                })
                .addOnFailureListener(e ->
                        showMessage("Failed to load movies: " + e.getMessage())
                );
    }

    private void showDatePicker() {

        Calendar calendar = Calendar.getInstance();

        new DatePickerDialog(this, (view, year, month, day) -> {

            edtDate.setText(String.format(
                    java.util.Locale.getDefault(),
                    "%04d-%02d-%02d",
                    year, month + 1, day
            ));

        }, calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTimePicker() {

        Calendar calendar = Calendar.getInstance();

        new TimePickerDialog(this, (view, hour, minute) -> {

            edtTime.setText(String.format(
                    java.util.Locale.getDefault(),
                    "%02d:%02d",
                    hour, minute
            ));

        }, calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE), true).show();
    }

    private Map<String, Object> getScheduleData() {

        if (movieIds.isEmpty()) {
            showMessage("Add a movie first");
            return null;
        }

        String date = edtDate.getText().toString().trim();
        String time = edtTime.getText().toString().trim();
        String studio = edtStudio.getText().toString().trim();
        String priceText = edtPrice.getText().toString().trim();

        if (date.isEmpty() || time.isEmpty()
                || studio.isEmpty() || priceText.isEmpty()) {
            showMessage("Please complete all fields");
            return null;
        }

        double price;

        try {
            price = Double.parseDouble(priceText);

            if (price <= 0) {
                showMessage("Enter a valid price");
                return null;
            }

        } catch (NumberFormatException e) {
            showMessage("Invalid ticket price");
            return null;
        }

        int position = spnMovie.getSelectedItemPosition();

        if (position < 0 || position >= movieIds.size()) {
            showMessage("Select a movie");
            return null;
        }

        Map<String, Object> schedule = new HashMap<>();

        schedule.put("movieId", movieIds.get(position));
        schedule.put("movieTitle", movieNames.get(position));
        schedule.put("date", date);
        schedule.put("time", time);
        schedule.put("studio", studio);
        schedule.put("price", price);

        return schedule;
    }

    private void addSchedule() {

        Map<String, Object> schedule = getScheduleData();

        if (schedule == null) return;

        db.collection("schedules")
                .add(schedule)
                .addOnSuccessListener(ref -> {
                    showMessage("Schedule added successfully");
                    clearForm();
                    loadSchedules();
                })
                .addOnFailureListener(e ->
                        showMessage("Failed: " + e.getMessage())
                );
    }

    private void loadSchedules() {

        db.collection("schedules")
                .get()
                .addOnSuccessListener(snapshot -> {

                    scheduleListContainer.removeAllViews();

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {

                        String movie = doc.getString("movieTitle");
                        String date = doc.getString("date");
                        String time = doc.getString("time");
                        String studio = doc.getString("studio");
                        Object price = doc.get("price");

                        TextView item = new TextView(this);

                        item.setText(
                                "🎬 " + movie
                                        + "\n📅 " + date
                                        + "\n🕒 " + time
                                        + "\n🏢 Studio " + studio
                                        + "\n💰 Rp " + price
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

                        item.setOnClickListener(v -> selectSchedule(doc));

                        scheduleListContainer.addView(item);
                    }

                    if (snapshot.isEmpty()) {
                        TextView empty = new TextView(this);
                        empty.setText("No schedules available yet.");
                        empty.setTextColor(0xFFFFFFFF);
                        scheduleListContainer.addView(empty);
                    }
                })
                .addOnFailureListener(e ->
                        showMessage("Failed to load schedules: " + e.getMessage())
                );
    }

    private void selectSchedule(DocumentSnapshot doc) {

        selectedScheduleId = doc.getId();

        String movieId = doc.getString("movieId");

        for (int i = 0; i < movieIds.size(); i++) {
            if (movieIds.get(i).equals(movieId)) {
                spnMovie.setSelection(i);
                break;
            }
        }

        edtDate.setText(doc.getString("date"));
        edtTime.setText(doc.getString("time"));
        edtStudio.setText(doc.getString("studio"));

        Object price = doc.get("price");

        edtPrice.setText(price == null ? "" : String.valueOf(price));

        showMessage("Schedule selected");
    }

    private void updateSchedule() {

        if (selectedScheduleId == null) {
            showMessage("Select a schedule first");
            return;
        }

        Map<String, Object> schedule = getScheduleData();

        if (schedule == null) return;

        db.collection("schedules")
                .document(selectedScheduleId)
                .update(schedule)
                .addOnSuccessListener(unused -> {
                    showMessage("Schedule updated successfully");
                    clearForm();
                    loadSchedules();
                })
                .addOnFailureListener(e ->
                        showMessage("Failed: " + e.getMessage())
                );
    }

    private void deleteSchedule() {

        if (selectedScheduleId == null) {
            showMessage("Select a schedule first");
            return;
        }

        db.collection("schedules")
                .document(selectedScheduleId)
                .delete()
                .addOnSuccessListener(unused -> {
                    showMessage("Schedule deleted successfully");
                    clearForm();
                    loadSchedules();
                })
                .addOnFailureListener(e ->
                        showMessage("Failed: " + e.getMessage())
                );
    }

    private void clearForm() {

        selectedScheduleId = null;

        edtDate.setText("");
        edtTime.setText("");
        edtStudio.setText("");
        edtPrice.setText("");

        if (!movieIds.isEmpty()) {
            spnMovie.setSelection(0);
        }
    }

    private void showMessage(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}
