package com.example.hotelbooking_application;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {
    private List<Booking> bookingList;
    private Context context;

    public BookingAdapter(List<Booking> bookingList, Context context) {
        this.bookingList = bookingList;
        this.context = context;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.booking_card, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookingList.get(position);
        holder.hotelNameTextView.setText(booking.getHotelName());
        holder.locationTextView.setText(booking.getLocation());
        holder.guestsTextView.setText("Guests: " + booking.getGuests());
        holder.checkInTextView.setText("Check-In: " + booking.getCheckInDate());
        holder.checkOutTextView.setText("Check-Out: " + booking.getCheckOutDate());
        holder.roomCountTextView.setText("Rooms Booked: " + booking.getRoomCount());  // Display room count
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    public static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView hotelNameTextView, locationTextView, guestsTextView, checkInTextView, checkOutTextView, roomCountTextView;  // Added roomCountTextView

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            hotelNameTextView = itemView.findViewById(R.id.hotelName);
            locationTextView = itemView.findViewById(R.id.location);
            guestsTextView = itemView.findViewById(R.id.guests);
            checkInTextView = itemView.findViewById(R.id.checkInDate);
            checkOutTextView = itemView.findViewById(R.id.checkOutDate);
            roomCountTextView = itemView.findViewById(R.id.roomCount);  // Initialize room count text view
        }
    }
}
