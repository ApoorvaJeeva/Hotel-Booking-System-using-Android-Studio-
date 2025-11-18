package com.example.hotelbooking_application;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HotelAdapter extends RecyclerView.Adapter<HotelAdapter.HotelViewHolder> {

    private List<Hotel> hotelList;
    private Context context;
    private String username, checkIn, checkOut, room, guests, location;
    private DBHelper dbHelper;  // Add a DBHelper instance to check room availability

    public HotelAdapter(List<Hotel> hotelList, Context context, String username, String checkIn, String checkOut, String room, String guests, String location) {
        this.hotelList = hotelList;
        this.context = context;
        this.username = username;  // Store the username
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.room = room;
        this.guests = guests;
        this.location = location;
        this.dbHelper = new DBHelper(context);  // Initialize the DBHelper to access the database
    }

    @NonNull
    @Override
    public HotelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.hotel_card, parent, false);
        return new HotelViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HotelViewHolder holder, int position) {
        Hotel hotel = hotelList.get(position);
        holder.hotelName.setText(hotel.getName());
        holder.hotelLocation.setText(hotel.getLocation());
        holder.hotelPrice.setText("Rs " + hotel.getPrice() + " / night");
        holder.hotelImage.setImageResource(hotel.getImageResId());
        holder.hotelServices.setText(hotel.getServices());  // Set services to TextView

        // Check the total rooms booked by all users in this hotel for the selected dates
        int totalRoomsBooked = dbHelper.getTotalRoomsBooked(hotel.getName(), checkIn, checkOut); // Removed username

        if (totalRoomsBooked >= 7) {
            // Show "No rooms available" and disable further booking if the limit is reached
            holder.hotelAvailability.setText("No rooms available");
            holder.itemView.setEnabled(false);  // Disable the hotel card click if the limit is reached
        } else {
            // Allow booking and set the OnClickListener
            holder.hotelAvailability.setText("Available (" + (7 - totalRoomsBooked) + " rooms left)");
            holder.itemView.setEnabled(true);  // Enable the card if the room limit is not reached

            // Set an OnClickListener to open BookingActivity
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(context, BookingActivity.class);
                intent.putExtra("hotelName", hotel.getName());
                intent.putExtra("hotelPrice", hotel.getPrice());
                intent.putExtra("hotelDescription", hotel.getServices());
                intent.putExtra("hotelImageResId", hotel.getImageResId());
                intent.putExtra("location", location);
                intent.putExtra("checkIn", checkIn);
                intent.putExtra("checkOut", checkOut);
                intent.putExtra("room", room);
                intent.putExtra("guests", guests);
                intent.putExtra("USERNAME", username);
                context.startActivity(intent);
            });
        }
    }

    @Override
    public int getItemCount() {
        return hotelList.size();
    }

    public static class HotelViewHolder extends RecyclerView.ViewHolder {
        TextView hotelName, hotelLocation, hotelPrice, hotelServices, hotelAvailability;  // Add availability TextView
        ImageView hotelImage;

        public HotelViewHolder(@NonNull View itemView) {
            super(itemView);
            hotelName = itemView.findViewById(R.id.hotelName);
            hotelLocation = itemView.findViewById(R.id.hotelLocation);
            hotelPrice = itemView.findViewById(R.id.hotelPrice);
            hotelServices = itemView.findViewById(R.id.hotelServices);
            hotelImage = itemView.findViewById(R.id.hotelImage);
            hotelAvailability = itemView.findViewById(R.id.hotelAvailability);  // Initialize availability TextView
        }
    }
}
