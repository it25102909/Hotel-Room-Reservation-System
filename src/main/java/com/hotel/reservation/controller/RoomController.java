package com.hotel.reservation.controller;

import com.hotel.reservation.model.Person;
import com.hotel.reservation.model.Room;
import com.hotel.reservation.service.ReservationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@Controller
public class RoomController {

    private final ReservationService reservationService;

    public RoomController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/rooms")
    public String listRooms(@RequestParam(required = false) String type,
                            @RequestParam(required = false) Double maxPrice,
                            @RequestParam(required = false) String checkIn,
                            @RequestParam(required = false) String checkOut,
                            HttpSession session,
                            Model model) {
        Person user = (Person) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }

        LocalDate inDate = (checkIn != null && !checkIn.isEmpty()) ? LocalDate.parse(checkIn) : null;
        LocalDate outDate = (checkOut != null && !checkOut.isEmpty()) ? LocalDate.parse(checkOut) : null;

        if (inDate != null && outDate != null && !outDate.isAfter(inDate)) {
            model.addAttribute("error", "Check-out date must be after check-in date.");
        }

        List<Room> rooms = reservationService.searchAvailableRooms(type, maxPrice, inDate, outDate);

        model.addAttribute("user", user);
        model.addAttribute("rooms", rooms);
        model.addAttribute("selectedType", type != null ? type : "ALL");
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("checkIn", checkIn);
        model.addAttribute("checkOut", checkOut);
        return "rooms";
    }
}