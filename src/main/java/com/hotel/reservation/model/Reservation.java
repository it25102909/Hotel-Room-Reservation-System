package com.hotel.reservation.model;

import java.time.LocalDate;

public class Reservation implements Storable {
    private String reservationId;
    private String userId;
    private String roomNumber;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private int guests;
    private double totalPrice;
    private String status;

    public Reservation(String reservationId, String userId, String roomNumber, LocalDate checkIn, LocalDate checkOut, int guests, double totalPrice, String status) {
        this.reservationId = reservationId;
        this.userId = userId;
        this.roomNumber = roomNumber;
        this.checkIn = checkIn;
        setCheckOut(checkOut);
        this.guests = guests;
        this.totalPrice = totalPrice;
        this.status = status;
    }

    @Override
    public String toFileString() {
        return reservationId + "," + userId + "," + roomNumber + "," + checkIn + "," + checkOut + "," + guests + "," + String.format("%.2f", totalPrice) + "," + status;
    }

    public String getReservationId() { return reservationId; }
    public void setReservationId(String reservationId) { this.reservationId = reservationId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }

    public LocalDate getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDate checkOut) {
        if (this.checkIn != null && checkOut != null && !checkOut.isAfter(this.checkIn)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date.");
        }
        this.checkOut = checkOut;
    }

    public int getGuests() { return guests; }
    public void setGuests(int guests) { this.guests = guests; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}