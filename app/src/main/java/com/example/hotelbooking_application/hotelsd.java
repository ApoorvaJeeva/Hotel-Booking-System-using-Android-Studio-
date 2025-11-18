package com.example.hotelbooking_application;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class hotelsd extends AppCompatActivity {

    private RecyclerView recyclerViewHotels;
    private HotelAdapter hotelAdapter;
    private List<Hotel> hotelList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hotelsd);

        // Retrieve search parameters from the Intent extras
        String username = getIntent().getStringExtra("USERNAME");
        String location = getIntent().getStringExtra("location");
        String checkIn = getIntent().getStringExtra("checkIn");
        String checkOut = getIntent().getStringExtra("checkOut");
        String rooms = getIntent().getStringExtra("rooms");
        String guests = getIntent().getStringExtra("guests");

        // Display a Toast with the search details
        Toast.makeText(this, "Showing hotels in " + location, Toast.LENGTH_SHORT).show();

        // Initialize RecyclerView
        recyclerViewHotels = findViewById(R.id.recyclerViewHotels);
        recyclerViewHotels.setLayoutManager(new LinearLayoutManager(this));

        // Initialize the hotel list
        hotelList = new ArrayList<>();
        loadHotels(location);  // Pass the location to loadHotels

        // Sort hotels based on availability
        List<Hotel> sortedHotels = sortHotelsByAvailability(hotelList, checkIn, checkOut);

        // Set up the adapter with context and additional parameters
        hotelAdapter = new HotelAdapter(sortedHotels, this, username, checkIn, checkOut, rooms, guests, location);  // Pass the parameters to HotelAdapter
        recyclerViewHotels.setAdapter(hotelAdapter);
    }

    // Load the list of hotels with base prices, then add the room price
    private void loadHotels(String location) {
        hotelList.add(new Hotel("Skyline Suites", location, 2500, R.drawable.hotel4, "Free Breakfast, Free Wi-Fi, Beach Access"));
        hotelList.add(new Hotel("Seaside Serenity Resort", location, 1000, R.drawable.hotel1, "Free Wi-Fi, Breakfast included, Swimming Pool"));
        hotelList.add(new Hotel("Metro Haven", location, 3000, R.drawable.hotel6, "Free Wi-Fi, Gym, Airport Shuttle"));
        hotelList.add(new Hotel("Urban Oasis Hotel", location, 1800, R.drawable.hotel3, "Free Wi-Fi, Parking, Spa"));
        hotelList.add(new Hotel("Urban Retreat Hotel", location, 1000, R.drawable.hotel5, "Free Parking, Pool, Gym"));
        hotelList.add(new Hotel("Cityscape Suites", location, 1500, R.drawable.hotel2, "Free Parking, Pool, Spa, Gym"));
    }

    // Updated function to sort the hotels based on total room availability for all users
    private List<Hotel> sortHotelsByAvailability(List<Hotel> hotelList, String checkIn, String checkOut) {
        List<Hotel> availableHotels = new ArrayList<>();
        List<Hotel> nonAvailableHotels = new ArrayList<>();

        DBHelper dbHelper = new DBHelper(this);  // Initialize DBHelper to check availability

        for (Hotel hotel : hotelList) {
            // Get total rooms booked by all users for the hotel on the given dates
            int totalRoomsBooked = dbHelper.getTotalRoomsBooked(hotel.getName(), checkIn, checkOut);
            if (totalRoomsBooked < 7) {
                availableHotels.add(hotel);  // Add to available hotels if less than 7 rooms are booked
            } else {
                nonAvailableHotels.add(hotel);  // Add to non-available hotels otherwise
            }
        }

        // Combine available hotels (first) and non-available hotels (second)
        availableHotels.addAll(nonAvailableHotels);
        return availableHotels;
    }

    // Method to navigate back to HomeActivity if needed
    private void navigateToHomeActivity() {
        Intent intent = new Intent(hotelsd.this, HomeActivity.class);
        // Pass data to HomeActivity using intent extras
        intent.putExtra("location", getIntent().getStringExtra("location"));
        intent.putExtra("checkIn", getIntent().getStringExtra("checkIn"));
        intent.putExtra("checkOut", getIntent().getStringExtra("checkOut"));
        intent.putExtra("room", getIntent().getStringExtra("room"));
        intent.putExtra("guests", getIntent().getStringExtra("guests"));
        int roomPrice = getIntent().getIntExtra("price", 0);
        // You can adjust this based on your logic
        intent.putExtra("price", roomPrice);
        startActivity(intent);
    }
}
