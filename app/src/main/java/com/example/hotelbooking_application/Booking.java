package com.example.hotelbooking_application;

public class Booking {
    private String hotelName;
    private String location;
    private int guests;
    private String checkInDate;
    private String checkOutDate;
    private int roomCount;  // Add room count field

    public Booking(String hotelName, String location, int guests, String checkInDate, String checkOutDate, int roomCount) {
        this.hotelName = hotelName;
        this.location = location;
        this.guests = guests;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.roomCount = roomCount;  // Initialize room count
    }

    public String getHotelName() {
        return hotelName;
    }

    public String getLocation() {
        return location;
    }

    public int getGuests() {
        return guests;
    }

    public String getCheckInDate() {
        return checkInDate;
    }

    public String getCheckOutDate() {
        return checkOutDate;
    }

    public int getRoomCount() {
        return roomCount;  // Getter for room count
    }
}
