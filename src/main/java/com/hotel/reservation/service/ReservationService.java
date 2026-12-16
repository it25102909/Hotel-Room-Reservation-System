package com.hotel.reservation.service;

import com.hotel.reservation.model.Person;
import com.hotel.reservation.model.Reservation;
import com.hotel.reservation.model.Room;
import com.hotel.reservation.util.FileHandler;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReservationService {

    private static final String RESERVATIONS_FILE = "data/reservations.txt";
    private final FileHandler fileHandler;
    private final RoomService roomService;
    private final UserService userService;

    public ReservationService(FileHandler fileHandler, RoomService roomService, UserService userService) {
        this.fileHandler = fileHandler;
        this.roomService = roomService;
        this.userService = userService;
    }

    public List<Reservation> getAllReservations() {
        List<Reservation> list = new ArrayList<>();
        for (String line : fileHandler.readLines(RESERVATIONS_FILE)) {
            String[] parts = line.split(",");
            if (parts.length >= 8) {
                String resId = parts[0].trim();
                String userId = parts[1].trim();
                String roomNo = parts[2].trim();
                LocalDate checkIn = LocalDate.parse(parts[3].trim());
                LocalDate checkOut = LocalDate.parse(parts[4].trim());
                int guests = Integer.parseInt(parts[5].trim());
                double totalPrice = Double.parseDouble(parts[6].trim());
                String status = parts[7].trim();

                list.add(new Reservation(resId, userId, roomNo, checkIn, checkOut, guests, totalPrice, status));
            }
        }
        return list;
    }

    public List<Reservation> getReservationsByUser(String userId) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation r : getAllReservations()) {
            if (r.getUserId().equals(userId)) {
                result.add(r);
            }
        }
        return result;
    }

    public Reservation findById(String reservationId) {
        for (Reservation r : getAllReservations()) {
            if (r.getReservationId().equalsIgnoreCase(reservationId.trim())) {
                return r;
            }
        }
        return null;
    }

    public boolean isRoomAvailable(String roomNumber, LocalDate checkIn, LocalDate checkOut, String ignoreReservationId) {
        for (Reservation r : getAllReservations()) {
            if (ignoreReservationId != null && r.getReservationId().equalsIgnoreCase(ignoreReservationId)) {
                continue;
            }
            if (r.getRoomNumber().equalsIgnoreCase(roomNumber) && "CONFIRMED".equalsIgnoreCase(r.getStatus())) {
                boolean overlaps = checkIn.isBefore(r.getCheckOut()) && checkOut.isAfter(r.getCheckIn());
                if (overlaps) {
                    return false;
                }
            }
        }
        return true;
    }

    public List<Room> searchAvailableRooms(String type, Double maxPrice, LocalDate checkIn, LocalDate checkOut) {
        List<Room> results = new ArrayList<>();
        for (Room room : roomService.getAllRooms()) {
            if (!"AVAILABLE".equalsIgnoreCase(room.getStatus())) {
                continue;
            }
            if (type != null && !type.isEmpty() && !"ALL".equalsIgnoreCase(type) && !room.getType().equalsIgnoreCase(type)) {
                continue;
            }
            if (maxPrice != null && room.getPricePerNight() > maxPrice) {
                continue;
            }
            if (checkIn != null && checkOut != null && checkOut.isAfter(checkIn)) {
                if (!isRoomAvailable(room.getRoomNumber(), checkIn, checkOut, null)) {
                    continue;
                }
            }
            results.add(room);
        }
        return results;
    }

    public Reservation createReservation(String userId, String roomNumber, LocalDate checkIn, LocalDate checkOut, int guests) {
        Room room = validateBookingInputs(roomNumber, checkIn, checkOut, guests, null);

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        double totalPrice = room.calculatePrice(nights); // Polymorphism in action
        String newId = generateNextReservationId(getAllReservations());

        Reservation reservation = new Reservation(newId, userId, roomNumber, checkIn, checkOut, guests, totalPrice, "CONFIRMED");
        fileHandler.appendLine(RESERVATIONS_FILE, reservation.toFileString());
        return reservation;
    }

    public void updateReservation(String reservationId, String roomNumber, LocalDate checkIn, LocalDate checkOut, int guests) {
        Room room = validateBookingInputs(roomNumber, checkIn, checkOut, guests, reservationId);
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        double totalPrice = room.calculatePrice(nights);

        List<Reservation> all = getAllReservations();
        List<String> lines = new ArrayList<>();
        for (Reservation r : all) {
            if (r.getReservationId().equalsIgnoreCase(reservationId)) {
                r.setRoomNumber(roomNumber);
                r.setCheckIn(checkIn);
                r.setCheckOut(checkOut);
                r.setGuests(guests);
                r.setTotalPrice(totalPrice);
            }
            lines.add(r.toFileString());
        }
        fileHandler.writeLines(RESERVATIONS_FILE, lines, false);
    }

    public void cancelReservation(String reservationId) {
        List<Reservation> all = getAllReservations();
        List<String> lines = new ArrayList<>();
        for (Reservation r : all) {
            if (!r.getReservationId().equalsIgnoreCase(reservationId)) {
                lines.add(r.toFileString());
            }
        }
        fileHandler.writeLines(RESERVATIONS_FILE, lines, false);
    }

    public List<Reservation> searchReservations(String keyword, LocalDate date) {
        List<Reservation> results = new ArrayList<>();
        for (Reservation r : getAllReservations()) {
            boolean matchesKeyword = true;
            boolean matchesDate = true;

            if (keyword != null && !keyword.trim().isEmpty()) {
                String kw = keyword.trim().toLowerCase();
                Person customer = userService.findById(r.getUserId());
                String customerName = (customer != null) ? customer.getName().toLowerCase() : "";
                matchesKeyword = r.getReservationId().toLowerCase().contains(kw) || customerName.contains(kw);
            }

            if (date != null) {
                matchesDate = (!date.isBefore(r.getCheckIn()) && !date.isAfter(r.getCheckOut()));
            }

            if (matchesKeyword && matchesDate) {
                results.add(r);
            }
        }
        return results;
    }

    private Room validateBookingInputs(String roomNumber, LocalDate checkIn, LocalDate checkOut, int guests, String ignoreResId) {
        Room room = roomService.findByRoomNumber(roomNumber);
        if (room == null) {
            throw new IllegalArgumentException("Selected room does not exist.");
        }
        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("Check-in and Check-out dates are required.");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Check-in date cannot be in the past.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date.");
        }
        if (guests <= 0 || guests > room.getCapacity()) {
            throw new IllegalArgumentException("Number of guests must be between 1 and " + room.getCapacity() + ".");
        }
        if (!isRoomAvailable(roomNumber, checkIn, checkOut, ignoreResId)) {
            throw new IllegalArgumentException("Room " + roomNumber + " is already booked for the selected dates.");
        }
        return room;
    }

    private String generateNextReservationId(List<Reservation> list) {
        int max = 0;
        for (Reservation r : list) {
            if (r.getReservationId().startsWith("R")) {
                try {
                    int num = Integer.parseInt(r.getReservationId().substring(1));
                    if (num > max) max = num;
                } catch (NumberFormatException ignored) {}
            }
        }
        return String.format("R%03d", max + 1);
    }
}