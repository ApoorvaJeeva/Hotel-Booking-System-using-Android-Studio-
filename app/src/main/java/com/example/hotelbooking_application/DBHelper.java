package com.example.hotelbooking_application;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DBHelper extends SQLiteOpenHelper {

    // Database Name and Version
    private static final String DATABASE_NAME = "UserDB.db";
    private static final int DATABASE_VERSION = 3;

    // User Table Name and Columns
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_FIRST_NAME = "first_name";
    private static final String COLUMN_LAST_NAME = "last_name";
    private static final String COLUMN_MOBILE = "mobile";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_ADDRESS = "address";

    // Booking Table Name and Columns
    private static final String TABLE_BOOKINGS = "bookings";
    private static final String COLUMN_BOOKING_ID = "booking_id";
    private static final String COLUMN_BOOKING_NAME = "booking_name";
    private static final String COLUMN_HOTEL_NAME = "hotel_name";
    private static final String COLUMN_LOCATION = "location";
    private static final String COLUMN_GUESTS = "guests";
    private static final String COLUMN_ROOM_COUNT = "room_count"; // Column for room count
    private static final String COLUMN_CHECK_IN_DATE = "check_in_date";
    private static final String COLUMN_CHECK_OUT_DATE = "check_out_date";

    // Constructor
    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users Table
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_FIRST_NAME + " TEXT, "
                + COLUMN_LAST_NAME + " TEXT, "
                + COLUMN_MOBILE + " TEXT, "
                + COLUMN_EMAIL + " TEXT UNIQUE, "
                + COLUMN_PASSWORD + " TEXT, "
                + COLUMN_ADDRESS + " TEXT)";
        db.execSQL(CREATE_USERS_TABLE);
        Log.d("DBHelper", "Users table created.");

        // Create Bookings Table
        String CREATE_BOOKINGS_TABLE = "CREATE TABLE " + TABLE_BOOKINGS + "("
                + COLUMN_BOOKING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_BOOKING_NAME + " TEXT, "
                + COLUMN_HOTEL_NAME + " TEXT, "
                + COLUMN_LOCATION + " TEXT, "
                + COLUMN_GUESTS + " INTEGER, "
                + COLUMN_ROOM_COUNT + " INTEGER, "  // Added room count column
                + COLUMN_CHECK_IN_DATE + " TEXT, "
                + COLUMN_CHECK_OUT_DATE + " TEXT)";
        db.execSQL(CREATE_BOOKINGS_TABLE);
        Log.d("DBHelper", "Bookings table created.");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            // Add room_count column if upgrading from a version below 3
            db.execSQL("ALTER TABLE " + TABLE_BOOKINGS + " ADD COLUMN " + COLUMN_ROOM_COUNT + " INTEGER DEFAULT 1");
            Log.d("DBHelper", "Upgraded database, added room count column.");
        }
    }

    // Insert a new user
    public boolean insertUser(String firstName, String lastName, String mobile, String email, String password, String address) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_FIRST_NAME, firstName);
        values.put(COLUMN_LAST_NAME, lastName);
        values.put(COLUMN_MOBILE, mobile);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_ADDRESS, address);

        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result != -1; // Returns true if user inserted successfully
    }

    // Check if the email and password match for login
    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ID},
                COLUMN_EMAIL + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{email, password}, null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    // Retrieve the first name of the user by email
    public String getUsernameByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_FIRST_NAME},
                COLUMN_EMAIL + "=?", new String[]{email}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            @SuppressLint("Range") String firstName = cursor.getString(cursor.getColumnIndex(COLUMN_FIRST_NAME));
            cursor.close();
            db.close();
            return firstName;
        }

        cursor.close();
        db.close();
        return null; // Return null if no user is found
    }

    // Insert a new booking with room count
    public boolean insertBooking(String bookingName, String hotelName, String location, int guests, int roomCount, String checkInDate, String checkOutDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_BOOKING_NAME, bookingName);
        values.put(COLUMN_HOTEL_NAME, hotelName);
        values.put(COLUMN_LOCATION, location);
        values.put(COLUMN_GUESTS, guests);
        values.put(COLUMN_ROOM_COUNT, roomCount); // Insert room count
        values.put(COLUMN_CHECK_IN_DATE, checkInDate);
        values.put(COLUMN_CHECK_OUT_DATE, checkOutDate);

        long result1 = db.insert(TABLE_BOOKINGS, null, values);
        db.close();
        Log.d("DBHelper", "Inserting booking: " + bookingName + ", Hotel: " + hotelName);
        return result1 != -1;  // Returns true if booking is inserted successfully
    }

    // Retrieve all bookings by booking name
    public Cursor getBookingsByName(String bookingName) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_BOOKINGS, null, COLUMN_BOOKING_NAME + "=?",
                new String[]{bookingName}, null, null, COLUMN_CHECK_IN_DATE + " DESC");
    }

    // Check total rooms booked for the same hotel and date range (across all users)
    public int getTotalRoomsBooked(String hotelName, String checkInDate, String checkOutDate) {
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT SUM(" + COLUMN_ROOM_COUNT + ") FROM " + TABLE_BOOKINGS +
                " WHERE " + COLUMN_HOTEL_NAME + "=? AND " +
                COLUMN_CHECK_IN_DATE + "=? AND " +
                COLUMN_CHECK_OUT_DATE + "=?";

        Cursor cursor = db.rawQuery(query, new String[]{hotelName, checkInDate, checkOutDate});

        int totalRoomsBooked = 0;
        if (cursor.moveToFirst()) {
            totalRoomsBooked = cursor.getInt(0);  // Get the sum of rooms booked
        }

        cursor.close();
        db.close();

        return totalRoomsBooked;
    }
}
