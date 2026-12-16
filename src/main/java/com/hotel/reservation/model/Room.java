package com.hotel.reservation.model;

public abstract class Room implements Storable {
    private String roomNumber;
    private String type;
    private double pricePerNight;
    private int capacity;
    private String status;

    public Room(String roomNumber, String type, double pricePerNight, int capacity, String status) {
        this.roomNumber = roomNumber;
        this.type = type;
        setPricePerNight(pricePerNight);
        setCapacity(capacity);
        this.status = status;
    }

    public abstract double calculatePrice(long nights);

    @Override
    public String toFileString() {
        return roomNumber + "," + type + "," + String.format("%.2f", pricePerNight) + "," + capacity + "," + status;
    }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(double pricePerNight) {
        if (pricePerNight < 0) throw new IllegalArgumentException("Price cannot be negative");
        this.pricePerNight = pricePerNight;
    }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be at least 1");
        this.capacity = capacity;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}