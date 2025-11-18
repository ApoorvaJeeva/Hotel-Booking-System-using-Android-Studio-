package com.example.hotelbooking_application;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class BookingListActivity extends AppCompatActivity {
    private RecyclerView recyclerViewBookings;
    private BookingAdapter bookingAdapter;
    private List<Booking> bookingList;
    private TextView greetingTextView;
    private Button backButton; // Declare back button
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_list);  // Your custom XML for booking list

        // Initialize UI components
        greetingTextView = findViewById(R.id.greetingTextView);
        recyclerViewBookings = findViewById(R.id.recyclerViewBookings);
        backButton = findViewById(R.id.backButton); // Initialize back button
        recyclerViewBookings.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new DBHelper(this);

        // Get the booking name passed from the previous activity
        String bookingName = getIntent().getStringExtra("booking_name");

        // Load bookings from the database
        loadBookings(bookingName);

        // Set up adapter
        bookingAdapter = new BookingAdapter(bookingList, this);
        recyclerViewBookings.setAdapter(bookingAdapter);

        // Set the greeting message
        if (bookingName != null) {
            greetingTextView.setText(bookingName + "'s Bookings");
        } else {
            greetingTextView.setText("Your Bookings");
        }

        // Set up back button to navigate to HomeActivity
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(BookingListActivity.this, HomeActivity.class);
            startActivity(intent);
            finish(); // Finish this activity and return to home
        });
    }

    // Load bookings from the database
    private void loadBookings(String bookingName) {
        bookingList = new ArrayList<>();
        Cursor cursor = dbHelper.getBookingsByName(bookingName);

        if (cursor.moveToFirst()) {
            do {
                String hotelName = cursor.getString(cursor.getColumnIndex("hotel_name"));
                String location = cursor.getString(cursor.getColumnIndex("location"));
                int guests = cursor.getInt(cursor.getColumnIndex("guests"));
                int roomCount = cursor.getInt(cursor.getColumnIndex("room_count"));
                String checkIn = cursor.getString(cursor.getColumnIndex("check_in_date"));
                String checkOut = cursor.getString(cursor.getColumnIndex("check_out_date"));

                // Add booking with room count
                bookingList.add(new Booking(hotelName, location, guests, checkIn, checkOut, roomCount));
            } while (cursor.moveToNext());
        }
        cursor.close();
    }
}
