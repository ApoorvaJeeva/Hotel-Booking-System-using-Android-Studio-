package com.example.hotelbooking_application;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class BookingActivity extends AppCompatActivity {

    private ImageView hotelImageView;
    private TextView checkInDateTextView, checkOutDateTextView, numberOfDaysTextView, guestTextView, roomTypeTextView,
            pricePerNightTextView, totalPriceTextView, gstTextView, LocationTextView, heading, bookingNameTextView;
    private Button CBookingButton, backButton;

    private DBHelper dbHelper; // Declare DBHelper object

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        // Initialize payment method spinner
        Spinner paymentMethodSpinner = findViewById(R.id.paymentMethodSpinner);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.payment_methods_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        paymentMethodSpinner.setAdapter(adapter);

        // Initialize UI components
        hotelImageView = findViewById(R.id.hotelImageView);
        checkInDateTextView = findViewById(R.id.checkInDateTextView);
        checkOutDateTextView = findViewById(R.id.checkOutDateTextView);
        numberOfDaysTextView = findViewById(R.id.numberOfDaysTextView);
        guestTextView = findViewById(R.id.guestTextView);
        roomTypeTextView = findViewById(R.id.roomTypeTextView);
        pricePerNightTextView = findViewById(R.id.pricePerNightTextView);
        totalPriceTextView = findViewById(R.id.totalPriceTextView);
        gstTextView = findViewById(R.id.gstTextView);
        heading = findViewById(R.id.heading);
        LocationTextView = findViewById(R.id.LocationTextView);
        CBookingButton = findViewById(R.id.CBookingButton);
        backButton = findViewById(R.id.backButton);
        bookingNameTextView = findViewById(R.id.bookingNameTextView);

        dbHelper = new DBHelper(this); // Initialize DBHelper

        // Retrieve data passed from previous activity
        String checkInDate = getIntent().getStringExtra("checkIn");
        String checkOutDate = getIntent().getStringExtra("checkOut");
        String room = getIntent().getStringExtra("room");
        String guests = getIntent().getStringExtra("guests");
        String location = getIntent().getStringExtra("location");
        String hotelName = getIntent().getStringExtra("hotelName");
        int hotelImageResId = getIntent().getIntExtra("hotelImageResId", 0);
        int pricePerNight = getIntent().getIntExtra("hotelPrice", 0);
        String username = getIntent().getStringExtra("USERNAME");

        // Calculate number of nights
        int numberOfNights = calculateNumberOfNights(checkInDate, checkOutDate);

        // Set the data to the UI components
        heading.setText(hotelName);
        LocationTextView.setText(location);
        hotelImageView.setImageResource(hotelImageResId);
        checkInDateTextView.setText(checkInDate);
        checkOutDateTextView.setText(checkOutDate);
        numberOfDaysTextView.setText(numberOfNights + " days");
        guestTextView.setText(guests);
        roomTypeTextView.setText(room);
        pricePerNightTextView.setText("Rs. " + pricePerNight);
        bookingNameTextView.setText(username);
        // Use the username directly as booking name
        String bookingName = username;

        // Calculate total cost
        double totalPrice = calculateTotalCost(numberOfNights, pricePerNight);
        totalPriceTextView.setText("Rs. " + (int) totalPrice);
        gstTextView.setText("Rs. " + (int) (totalPrice * 0.03));

        // Set click listener for the booking button
        CBookingButton.setOnClickListener(v -> {
            // Check total rooms booked by the user in the same hotel for the same dates
            int totalRoomsBooked = dbHelper.getTotalRoomsBooked(hotelName, checkInDate, checkOutDate);

            // If the user has already booked 7 or more rooms, prevent further booking
            if (totalRoomsBooked + Integer.parseInt(room) > 7) {
                Toast.makeText(getApplicationContext(), "Cannot book more than 7 rooms for the same hotel and dates", Toast.LENGTH_SHORT).show();
            } else {
                // Log details for debugging
                Log.d("BookingActivity", "Inserting booking: " + bookingName + ", Hotel: " + hotelName + ", Location: " + location + ", Guests: " + guests + ", CheckIn: " + checkInDate + ", CheckOut: " + checkOutDate);

                // Save booking to the database
                boolean isInserted = dbHelper.insertBooking(bookingName, hotelName, location, Integer.parseInt(guests), Integer.parseInt(room), checkInDate, checkOutDate);

                if (isInserted) {
                    Toast.makeText(getApplicationContext(), "Booking is done for " + bookingName + "!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(BookingActivity.this, BookingListActivity.class);
                    intent.putExtra("booking_name", bookingName);
                    startActivity(intent);
                } else {
                    Toast.makeText(getApplicationContext(), "Booking failed. Try again.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Handle back button click
        backButton.setOnClickListener(v -> finish()); // Close activity on click
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish(); // This will close the current activity and return to the previous one
    }

    // Method to calculate the number of nights based on dates
    private int calculateNumberOfNights(String checkIn, String checkOut) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy"); // Adjust date format if necessary
        try {
            // Parse the check-in and check-out dates
            Date checkInDate = dateFormat.parse(checkIn);
            Date checkOutDate = dateFormat.parse(checkOut);

            // Ensure that the check-out date is after the check-in date
            if (checkInDate != null && checkOutDate != null && checkInDate.before(checkOutDate)) {
                // Calculate the difference in milliseconds
                long diffInMillies = checkOutDate.getTime() - checkInDate.getTime();
                // Convert the difference from milliseconds to days
                return (int) TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return 0; // Return 0 in case of parsing error or invalid dates
    }

    // Function to calculate total cost
    private double calculateTotalCost(int numberOfNights, int pricePerNight) {
        double additionalServices = 1000; // Fixed additional service charge
        double subtotal = (numberOfNights * pricePerNight);
        double gst = subtotal * 0.05; // 8% GST
        return subtotal + gst + additionalServices; // Total cost including GST and additional services
    }
}
