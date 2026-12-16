package com.hotel.reservation.service;

import com.hotel.reservation.model.*;
import com.hotel.reservation.util.FileHandler;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RoomService {

    private static final String ROOMS_FILE = "data/rooms.txt";
    private final FileHandler fileHandler;

    public RoomService(FileHandler fileHandler) {
        this.fileHandler = fileHandler;
    }

    public List<Room> getAllRooms() {
        List<Room> rooms = new ArrayList<>();
        for (String line : fileHandler.readLines(ROOMS_FILE)) {
            String[] parts = line.split(",");
            if (parts.length >= 5) {
                String roomNumber = parts[0].trim();
                String type = parts[1].trim().toUpperCase();
                double price = Double.parseDouble(parts[2].trim());
                int capacity = Integer.parseInt(parts[3].trim());
                String status = parts[4].trim();

                rooms.add(createRoomInstance(roomNumber, type, price, capacity, status));
            }
        }
        return rooms;
    }

    public Room findByRoomNumber(String roomNumber) {
        for (Room room : getAllRooms()) {
            if (room.getRoomNumber().equalsIgnoreCase(roomNumber.trim())) {
                return room;
            }
        }
        return null;
    }

    public void addRoom(String roomNumber, String type, double pricePerNight, int capacity) {
        if (findByRoomNumber(roomNumber) != null) {
            throw new IllegalArgumentException("Room number " + roomNumber + " already exists.");
        }
        Room room = createRoomInstance(roomNumber.trim(), type.trim().toUpperCase(), pricePerNight, capacity, "AVAILABLE");
        fileHandler.appendLine(ROOMS_FILE, room.toFileString());
    }

    public void updateRoom(String roomNumber, String type, double pricePerNight, int capacity, String status) {
        List<Room> rooms = getAllRooms();
        List<String> lines = new ArrayList<>();

        for (Room r : rooms) {
            if (r.getRoomNumber().equalsIgnoreCase(roomNumber.trim())) {
                Room updated = createRoomInstance(roomNumber.trim(), type.trim().toUpperCase(), pricePerNight, capacity, status);
                lines.add(updated.toFileString());
            } else {
                lines.add(r.toFileString());
            }
        }
        fileHandler.writeLines(ROOMS_FILE, lines, false);
    }

    public void deleteRoom(String roomNumber) {
        List<Room> rooms = getAllRooms();
        List<String> lines = new ArrayList<>();
        for (Room r : rooms) {
            if (!r.getRoomNumber().equalsIgnoreCase(roomNumber.trim())) {
                lines.add(r.toFileString());
            }
        }
        fileHandler.writeLines(ROOMS_FILE, lines, false);
    }

    private Room createRoomInstance(String roomNumber, String type, double pricePerNight, int capacity, String status) {
        return switch (type) {
            case "DELUXE" -> new DeluxeRoom(roomNumber, pricePerNight, capacity, status);
            case "SUITE" -> new SuiteRoom(roomNumber, pricePerNight, capacity, status);
            default -> new StandardRoom(roomNumber, pricePerNight, capacity, status);
        };
    }
}