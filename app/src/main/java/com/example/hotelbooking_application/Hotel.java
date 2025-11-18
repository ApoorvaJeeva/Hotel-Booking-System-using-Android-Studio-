package com.example.hotelbooking_application;

public class Hotel {
    private String name;
    private String location;
    private int price;
    private int imageResId;
    private String services; // New field for additional services

    public Hotel(String name, String location, int price, int imageResId, String services) {
        this.name = name;
        this.location = location;
        this.price = price;
        this.imageResId = imageResId;
        this.services = services;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public int getPrice() {
        return price;
    }

    public int getImageResId() {
        return imageResId;
    }

    public String getServices() {
        return services;
    }

}
