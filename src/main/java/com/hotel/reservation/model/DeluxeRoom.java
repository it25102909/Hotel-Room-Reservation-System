package com.hotel.reservation.model;

public class DeluxeRoom extends Room {
    public DeluxeRoom(String roomNumber, double pricePerNight, int capacity, String status) {
        super(roomNumber, "DELUXE", pricePerNight, capacity, status);
    }

    @Override
    public double calculatePrice(long nights) {
        double base = getPricePerNight() * nights;
        return base + (base * 0.10); // 10% service charge
    }
}