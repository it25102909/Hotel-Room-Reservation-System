package com.hotel.reservation.controller;

import com.hotel.reservation.model.Person;
import com.hotel.reservation.model.Reservation;
import com.hotel.reservation.model.Room;
import com.hotel.reservation.service.ReservationService;
import com.hotel.reservation.service.RoomService;
import com.hotel.reservation.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ReservationService reservationService;
    private final RoomService roomService;
    private final UserService userService;

    public AdminController(ReservationService reservationService, RoomService roomService, UserService userService) {
        this.reservationService = reservationService;
        this.roomService = roomService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) String keyword,
                            @RequestParam(required = false) String date,
                            HttpSession session,
                            Model model) {
        Person user = (Person) session.getAttribute("loggedInUser");
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        LocalDate searchDate = (date != null && !date.isEmpty()) ? LocalDate.parse(date) : null;
        List<Reservation> reservations = reservationService.searchReservations(keyword, searchDate);
        List<Room> rooms = roomService.getAllRooms();

        Map<String, String> userNames = new HashMap<>();
        for (Person p : userService.getAllUsers()) {
            userNames.put(p.getUserId(), p.getName());
        }

        model.addAttribute("user", user);
        model.addAttribute("reservations", reservations);
        model.addAttribute("userNames", userNames);
        model.addAttribute("rooms", rooms);
        model.addAttribute("keyword", keyword);
        model.addAttribute("date", date);
        return "admin-dashboard";
    }

    @PostMapping("/rooms/add")
    public String addRoom(@RequestParam String roomNumber,
                          @RequestParam String type,
                          @RequestParam double pricePerNight,
                          @RequestParam int capacity,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        Person user = (Person) session.getAttribute("loggedInUser");
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }
        try {
            roomService.addRoom(roomNumber, type, pricePerNight, capacity);
            redirectAttributes.addFlashAttribute("success", "Room " + roomNumber + " added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/rooms/update")
    public String updateRoom(@RequestParam String roomNumber,
                             @RequestParam String type,
                             @RequestParam double pricePerNight,
                             @RequestParam int capacity,
                             @RequestParam String status,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        Person user = (Person) session.getAttribute("loggedInUser");
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }
        try {
            roomService.updateRoom(roomNumber, type, pricePerNight, capacity, status);
            redirectAttributes.addFlashAttribute("success", "Room " + roomNumber + " updated!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/rooms/delete/{roomNumber}")
    public String deleteRoom(@PathVariable String roomNumber,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        Person user = (Person) session.getAttribute("loggedInUser");
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }
        roomService.deleteRoom(roomNumber);
        redirectAttributes.addFlashAttribute("success", "Room " + roomNumber + " deleted.");
        return "redirect:/admin/dashboard";
    }
}