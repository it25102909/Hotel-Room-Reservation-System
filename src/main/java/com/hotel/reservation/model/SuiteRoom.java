package com.hotel.reservation.model;

public class SuiteRoom extends Room {
    public SuiteRoom(String roomNumber, double pricePerNight, int capacity, String status) {
        super(roomNumber, "SUITE", pricePerNight, capacity, status);
    }

    @Override
    public double calculatePrice(long nights) {
        double base = getPricePerNight() * nights;
        return base + (base * 0.20); // 20% luxury fee
    }
}