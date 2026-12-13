package com.example.movietheatermanagementsystem;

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
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ManageSeatsActivity extends AppCompatActivity {

    private FirebaseFirestore db;

    private Spinner spnSchedule;
    private Spinner spnSeatStatus;

    private EditText edtSeatNumber;

    private Button btnAddSeat;
    private Button btnUpdateSeat;
    private Button btnDeleteSeat;
    private Button btnClearSeat;
    private Button btnBack;
    private Button btnGenerateSeats;

    private LinearLayout seatListContainer;

    private final ArrayList<String> scheduleNames = new ArrayList<>();
    private final ArrayList<String> scheduleIds = new ArrayList<>();

    private String selectedSeatId = null;

    private static final int TOTAL_SEATS = 56;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_seats);

        db = FirebaseFirestore.getInstance();

        btnBack = findViewById(R.id.btnBackDashboard);

        spnSchedule = findViewById(R.id.spnSchedule);
        spnSeatStatus = findViewById(R.id.spnSeatStatus);
        edtSeatNumber = findViewById(R.id.edtSeatNumber);

        btnAddSeat = findViewById(R.id.btnAddSeat);
        btnUpdateSeat = findViewById(R.id.btnUpdateSeat);
        btnDeleteSeat = findViewById(R.id.btnDeleteSeat);
        btnClearSeat = findViewById(R.id.btnClearSeat);
        btnGenerateSeats = findViewById(R.id.btnGenerateSeats);

        seatListContainer = findViewById(R.id.seatListContainer);

        btnBack.setOnClickListener(v -> finish());

        setupStatusSpinner();

        btnAddSeat.setOnClickListener(v -> addSeat());
        btnUpdateSeat.setOnClickListener(v -> updateSeat());
        btnDeleteSeat.setOnClickListener(v -> deleteSeat());
        btnClearSeat.setOnClickListener(v -> clearForm());

        btnGenerateSeats.setOnClickListener(v -> generateSeats());

        loadSchedules();
    }

    private void setupStatusSpinner() {

        String[] statuses = {"Available", "Booked"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statuses
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spnSeatStatus.setAdapter(adapter);
    }

    private void loadSchedules() {

        db.collection("schedules")
                .get()
                .addOnSuccessListener(snapshot -> {

                    scheduleNames.clear();
                    scheduleIds.clear();

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {

                        String movie = doc.getString("movieTitle");
                        String date = doc.getString("date");
                        String time = doc.getString("time");
                        String studio = doc.getString("studio");

                        String label = (movie == null ? "Movie" : movie)
                                + " | " + (date == null ? "" : date)
                                + " | " + (time == null ? "" : time)
                                + " | Studio " + (studio == null ? "" : studio);

                        scheduleNames.add(label);
                        scheduleIds.add(doc.getId());
                    }

                    if (scheduleNames.isEmpty()) {
                        scheduleNames.add("No schedules available");
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_spinner_item,
                            scheduleNames
                    );

                    adapter.setDropDownViewResource(
                            android.R.layout.simple_spinner_dropdown_item
                    );

                    spnSchedule.setAdapter(adapter);

                    loadSeats();
                })
                .addOnFailureListener(e ->
                        showMessage("Failed to load schedules: " + e.getMessage())
                );
    }

    // GENERATE 56 SEATS AUTOMATICALLY

    private void generateSeats() {

        if (scheduleIds.isEmpty()) {
            showMessage("Please create a schedule first");
            return;
        }

        int position = spnSchedule.getSelectedItemPosition();

        if (position < 0 || position >= scheduleIds.size()) {
            showMessage("Please select a schedule");
            return;
        }

        String scheduleId = scheduleIds.get(position);
        String scheduleName = scheduleNames.get(position);

        btnGenerateSeats.setEnabled(false);
        btnGenerateSeats.setText("Generating...");

        db.collection("seats")
                .whereEqualTo("scheduleId", scheduleId)
                .get()
                .addOnSuccessListener(snapshot -> {

                    Set<String> existingSeats = new HashSet<>();

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        String seatNumber = doc.getString("seatNumber");

                        if (seatNumber != null) {
                            existingSeats.add(seatNumber.toUpperCase());
                        }
                    }

                    int existingCount = snapshot.size();

                    if (existingCount >= TOTAL_SEATS) {
                        showMessage("This schedule already has 56 or more seats.");

                        btnGenerateSeats.setEnabled(true);
                        btnGenerateSeats.setText("Generate 56 Seats");

                        return;
                    }

                    WriteBatch batch = db.batch();

                    int generatedCount = 0;

                    String[] rows = {"A", "B", "C", "D", "E", "F", "G"};

                    for (String row : rows) {

                        for (int number = 1; number <= 8; number++) {

                            String seatNumber = row + number;

                            if (existingSeats.contains(seatNumber)) {
                                continue;
                            }

                            if (existingCount + generatedCount >= TOTAL_SEATS) {
                                break;
                            }

                            Map<String, Object> seat = new HashMap<>();

                            seat.put("scheduleId", scheduleId);
                            seat.put("scheduleName", scheduleName);
                            seat.put("seatNumber", seatNumber);
                            seat.put("status", "Available");

                            batch.set(
                                    db.collection("seats").document(),
                                    seat
                            );

                            generatedCount++;
                        }

                        if (existingCount + generatedCount >= TOTAL_SEATS) {
                            break;
                        }
                    }

                    if (generatedCount == 0) {

                        showMessage("No additional seats to generate.");

                        btnGenerateSeats.setEnabled(true);
                        btnGenerateSeats.setText("Generate 56 Seats");

                        return;
                    }

                    final int finalGeneratedCount = generatedCount;

                    batch.commit()
                            .addOnSuccessListener(unused -> {

                                showMessage(
                                        finalGeneratedCount
                                                + " seats generated successfully!"
                                );

                                loadSeats();

                                btnGenerateSeats.setEnabled(true);
                                btnGenerateSeats.setText("Generate 56 Seats");
                            })
                            .addOnFailureListener(e -> {

                                showMessage(
                                        "Failed to generate seats: " + e.getMessage()
                                );

                                btnGenerateSeats.setEnabled(true);
                                btnGenerateSeats.setText("Generate 56 Seats");
                            });
                })
                .addOnFailureListener(e -> {

                    showMessage("Failed to check existing seats: " + e.getMessage());

                    btnGenerateSeats.setEnabled(true);
                    btnGenerateSeats.setText("Generate 56 Seats");
                });
    }

    private Map<String, Object> getSeatData() {

        if (scheduleIds.isEmpty()) {
            showMessage("Please create a schedule first");
            return null;
        }

        String seatNumber = edtSeatNumber.getText()
                .toString().trim().toUpperCase();

        if (seatNumber.isEmpty()) {
            edtSeatNumber.setError("Enter seat number");
            return null;
        }

        int position = spnSchedule.getSelectedItemPosition();

        if (position < 0 || position >= scheduleIds.size()) {
            showMessage("Please select a schedule");
            return null;
        }

        Map<String, Object> seat = new HashMap<>();

        seat.put("scheduleId", scheduleIds.get(position));
        seat.put("scheduleName", scheduleNames.get(position));
        seat.put("seatNumber", seatNumber);
        seat.put("status", spnSeatStatus.getSelectedItem().toString());

        return seat;
    }

    private void addSeat() {

        Map<String, Object> seat = getSeatData();

        if (seat == null) return;

        String scheduleId = (String) seat.get("scheduleId");
        String seatNumber = (String) seat.get("seatNumber");

        db.collection("seats")
                .whereEqualTo("scheduleId", scheduleId)
                .whereEqualTo("seatNumber", seatNumber)
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (!snapshot.isEmpty()) {
                        showMessage("This seat already exists for this schedule");
                        return;
                    }

                    db.collection("seats")
                            .add(seat)
                            .addOnSuccessListener(ref -> {
                                showMessage("Seat added successfully");
                                clearForm();
                                loadSeats();
                            })
                            .addOnFailureListener(e ->
                                    showMessage("Failed: " + e.getMessage())
                            );
                })
                .addOnFailureListener(e ->
                        showMessage("Failed: " + e.getMessage())
                );
    }

    private void loadSeats() {

        db.collection("seats")
                .get()
                .addOnSuccessListener(snapshot -> {

                    seatListContainer.removeAllViews();

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {

                        String schedule = doc.getString("scheduleName");
                        String seatNumber = doc.getString("seatNumber");
                        String status = doc.getString("status");

                        TextView item = new TextView(this);

                        item.setText(
                                "🎬 " + schedule
                                        + "\n💺 Seat: " + seatNumber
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

                        item.setOnClickListener(v -> selectSeat(doc));

                        seatListContainer.addView(item);
                    }

                    if (snapshot.isEmpty()) {
                        TextView empty = new TextView(this);
                        empty.setText("No seats available yet.");
                        empty.setTextColor(0xFFFFFFFF);
                        empty.setGravity(Gravity.CENTER);
                        empty.setPadding(20, 30, 20, 30);

                        seatListContainer.addView(empty);
                    }
                })
                .addOnFailureListener(e ->
                        showMessage("Failed to load seats: " + e.getMessage())
                );
    }

    private void selectSeat(DocumentSnapshot doc) {

        selectedSeatId = doc.getId();

        String scheduleId = doc.getString("scheduleId");

        for (int i = 0; i < scheduleIds.size(); i++) {
            if (scheduleIds.get(i).equals(scheduleId)) {
                spnSchedule.setSelection(i);
                break;
            }
        }

        edtSeatNumber.setText(doc.getString("seatNumber"));

        String status = doc.getString("status");

        if ("Booked".equals(status)) {
            spnSeatStatus.setSelection(1);
        } else {
            spnSeatStatus.setSelection(0);
        }

        showMessage("Seat selected");
    }

    private void updateSeat() {

        if (selectedSeatId == null) {
            showMessage("Select a seat first");
            return;
        }

        Map<String, Object> seat = getSeatData();

        if (seat == null) return;

        String scheduleId = (String) seat.get("scheduleId");
        String seatNumber = (String) seat.get("seatNumber");

        db.collection("seats")
                .whereEqualTo("scheduleId", scheduleId)
                .whereEqualTo("seatNumber", seatNumber)
                .get()
                .addOnSuccessListener(snapshot -> {

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        if (!doc.getId().equals(selectedSeatId)) {
                            showMessage("This seat already exists for this schedule");
                            return;
                        }
                    }

                    db.collection("seats")
                            .document(selectedSeatId)
                            .update(seat)
                            .addOnSuccessListener(unused -> {
                                showMessage("Seat updated successfully");
                                clearForm();
                                loadSeats();
                            })
                            .addOnFailureListener(e ->
                                    showMessage("Failed: " + e.getMessage())
                            );
                })
                .addOnFailureListener(e ->
                        showMessage("Failed: " + e.getMessage())
                );
    }

    private void deleteSeat() {

        if (selectedSeatId == null) {
            showMessage("Select a seat first");
            return;
        }

        db.collection("seats")
                .document(selectedSeatId)
                .delete()
                .addOnSuccessListener(unused -> {
                    showMessage("Seat deleted successfully");
                    clearForm();
                    loadSeats();
                })
                .addOnFailureListener(e ->
                        showMessage("Failed: " + e.getMessage())
                );
    }

    private void clearForm() {

        selectedSeatId = null;

        edtSeatNumber.setText("");

        if (!scheduleIds.isEmpty()) {
            spnSchedule.setSelection(0);
        }

        spnSeatStatus.setSelection(0);
    }

    private void showMessage(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}
