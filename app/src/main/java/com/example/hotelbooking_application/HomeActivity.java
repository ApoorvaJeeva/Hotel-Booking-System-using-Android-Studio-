package com.example.hotelbooking_application;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class HomeActivity extends AppCompatActivity {

    private AutoCompleteTextView locationAutoComplete;
    private EditText checkInDate, checkOutDate, guestCount, roomCount;
    private Button searchButton, viewHistoryButton;
    private Calendar calendar;
    private TextView greetingTextView;
    private int year, month, day;

    // Declare username as a class-level variable
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Initialize UI components
        locationAutoComplete = findViewById(R.id.locationAutoComplete);
        checkInDate = findViewById(R.id.checkInDate);
        checkOutDate = findViewById(R.id.checkOutDate);
        guestCount = findViewById(R.id.guestCount);
        roomCount = findViewById(R.id.roomCount);
        searchButton = findViewById(R.id.searchButton);
        viewHistoryButton = findViewById(R.id.viewHistoryButton);  // Initialize the view history button
        greetingTextView = findViewById(R.id.greetingTextView);

        // Get the username from the intent
        Intent intent = getIntent();
        username = intent.getStringExtra("USERNAME");

        // Set the greeting message
        if (username != null) {
            greetingTextView.setText("Hi " + username + ", Ready for booking?");
        } else {
            greetingTextView.setText("Hi, Ready for booking?");
        }

        // Set up the location dropdown (AutoCompleteTextView)
        String[] locations = getResources().getStringArray(R.array.locations_array);
        ArrayAdapter<String> locationAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, locations);
        locationAutoComplete.setAdapter(locationAdapter);

        // Initialize Calendar
        calendar = Calendar.getInstance();

        // Set up date picker for Check-In
        checkInDate.setOnClickListener(v -> showDatePickerDialog(true));

        // Set up date picker for Check-Out
        checkOutDate.setOnClickListener(v -> showDatePickerDialog(false));

        // Add TextWatcher for the room count field
        roomCount.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                validateRoomAndGuestCounts();
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });

        // Add TextWatcher for the guest count field
        guestCount.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                validateRoomAndGuestCounts();
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });

        // Set up the search button click listener
        searchButton.setOnClickListener(this::validateInputs);

        // Set up the view history button click listener
        viewHistoryButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, BookingListActivity.class);
                // Pass the booking name or username if needed
                intent.putExtra("booking_name", username);  // Pass the username if needed for bookings
                startActivity(intent);
            }
        });
    }

    // Show date picker for check-in or check-out
    private void showDatePickerDialog(final boolean isCheckIn) {
        year = calendar.get(Calendar.YEAR);
        month = calendar.get(Calendar.MONTH);
        day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String date = String.format("%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear);
                    if (isCheckIn) {
                        checkInDate.setText(date);
                    } else {
                        checkOutDate.setText(date);
                    }
                }, year, month, day);

        datePickerDialog.show();
    }

    // Validate inputs and navigate to hotelsd activity
    private void validateInputs(View view) {
        String location = locationAutoComplete.getText().toString().trim();
        String checkIn = checkInDate.getText().toString().trim();
        String checkOut = checkOutDate.getText().toString().trim();
        String guests = guestCount.getText().toString().trim();
        String rooms = roomCount.getText().toString().trim();

        // Check if all fields are filled
        if (location.isEmpty() || checkIn.isEmpty() || checkOut.isEmpty() || guests.isEmpty() || rooms.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if check-out date is after check-in date
        if (!isCheckOutAfterCheckIn(checkIn, checkOut)) {
            Toast.makeText(getApplicationContext(), "Check-out date must be after check-in date", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate check-in date (today or future)
        if (!isCheckInValid(checkIn)) {
            Toast.makeText(getApplicationContext(), "Check-in date must be today or in the future", Toast.LENGTH_SHORT).show();
            return;
        }

        // Convert input strings to integers
        int guestCountValue = Integer.parseInt(guests);
        int roomCountValue = Integer.parseInt(rooms);

        // Validate guest count based on room count
        if (guestCountValue < roomCountValue || guestCountValue > roomCountValue * 5) {
            Toast.makeText(getApplicationContext(), "The number of guests must be at least equal to the number of rooms and cannot exceed " + (roomCountValue * 5) + " guests", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create an intent to navigate to hotelsd activity
        Intent intent = new Intent(HomeActivity.this, hotelsd.class);
        // Pass data to hotelsd activity using intent extras
        intent.putExtra("location", location);
        intent.putExtra("checkIn", checkIn);
        intent.putExtra("checkOut", checkOut);
        intent.putExtra("guests", guests);
        intent.putExtra("rooms", rooms); // Pass room count
        intent.putExtra("USERNAME", username); // Pass the username

        // Start hotelsd activity
        startActivity(intent);
    }

    // Check if the check-in date is valid (today or future)
    private boolean isCheckInValid(String checkIn) {
        String[] checkInParts = checkIn.split("/");
        int checkInDay = Integer.parseInt(checkInParts[0]);
        int checkInMonth = Integer.parseInt(checkInParts[1]);
        int checkInYear = Integer.parseInt(checkInParts[2]);

        // Get today's date
        int todayDay = calendar.get(Calendar.DAY_OF_MONTH);
        int todayMonth = calendar.get(Calendar.MONTH) + 1; // January is 0
        int todayYear = calendar.get(Calendar.YEAR);

        // Compare dates
        if (checkInYear < todayYear) return false;
        if (checkInYear == todayYear && checkInMonth < todayMonth) return false;
        if (checkInYear == todayYear && checkInMonth == todayMonth && checkInDay < todayDay)
            return false;

        return true;
    }

    // Check if check-out date is after check-in date
    private boolean isCheckOutAfterCheckIn(String checkIn, String checkOut) {
        String[] checkInParts = checkIn.split("/");
        String[] checkOutParts = checkOut.split("/");

        int checkInDay = Integer.parseInt(checkInParts[0]);
        int checkInMonth = Integer.parseInt(checkInParts[1]);
        int checkInYear = Integer.parseInt(checkInParts[2]);

        int checkOutDay = Integer.parseInt(checkOutParts[0]);
        int checkOutMonth = Integer.parseInt(checkOutParts[1]);
        int checkOutYear = Integer.parseInt(checkOutParts[2]);

        // Convert dates to comparable integers
        int checkInDateInt = checkInYear * 10000 + checkInMonth * 100 + checkInDay;
        int checkOutDateInt = checkOutYear * 10000 + checkOutMonth * 100 + checkOutDay;

        return checkOutDateInt > checkInDateInt;
    }

    // Validate room and guest counts and show Toast messages
    private void validateRoomAndGuestCounts() {
        String roomCountText = roomCount.getText().toString().trim();
        String guestCountText = guestCount.getText().toString().trim();

        if (roomCountText.isEmpty() || guestCountText.isEmpty()) {
            return; // Don't validate if fields are empty
        }

        int roomCountValue = Integer.parseInt(roomCountText);
        int guestCountValue = Integer.parseInt(guestCountText);

        // Check if the number of rooms does not exceed 7
        if (roomCountValue > 7) {
            Toast.makeText(getApplicationContext(), "You can book a maximum of 7 rooms", Toast.LENGTH_SHORT).show();
            roomCount.setText("7"); // Set to the max allowed value
            return;
        }

        // Validate guest count
        int maxGuestsAllowed = roomCountValue * 5; // Maximum guests allowed is 5 per room

        if (guestCountValue < roomCountValue) {
            Toast.makeText(getApplicationContext(), "You need at least " + roomCountValue + " guests for " + roomCountValue + " rooms.", Toast.LENGTH_SHORT).show();
            guestCount.setText(String.valueOf(roomCountValue)); // Set to the minimum allowed value
            return;
        }

        if (guestCountValue > maxGuestsAllowed) {
            Toast.makeText(getApplicationContext(), "You can have a maximum of " + maxGuestsAllowed + " guests for " + roomCountValue + " rooms (5 guests per room).", Toast.LENGTH_SHORT).show();
            guestCount.setText(String.valueOf(maxGuestsAllowed)); // Set to the maximum allowed value
            return;
        }
    }
}
