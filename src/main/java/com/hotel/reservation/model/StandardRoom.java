package com.hotel.reservation.model;

public class StandardRoom extends Room {
    public StandardRoom(String roomNumber, double pricePerNight, int capacity, String status) {
        super(roomNumber, "STANDARD", pricePerNight, capacity, status);
    }

    @Override
    public double calculatePrice(long nights) {
        return getPricePerNight() * nights;
    }
}