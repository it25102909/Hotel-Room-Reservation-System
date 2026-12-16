package com.hotel.reservation.controller;

import com.hotel.reservation.model.Person;
import com.hotel.reservation.model.Reservation;
import com.hotel.reservation.model.Room;
import com.hotel.reservation.service.ReservationService;
import com.hotel.reservation.service.RoomService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
public class ReservationController {

    private final ReservationService reservationService;
    private final RoomService roomService;

    public ReservationController(ReservationService reservationService, RoomService roomService) {
        this.reservationService = reservationService;
        this.roomService = roomService;
    }

    @GetMapping("/reserve/{roomNumber}")
    public String showReservePage(@PathVariable String roomNumber,
                                  @RequestParam(required = false) String checkIn,
                                  @RequestParam(required = false) String checkOut,
                                  HttpSession session,
                                  Model model) {
        Person user = (Person) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        Room room = roomService.findByRoomNumber(roomNumber);
        if (room == null) {
            return "redirect:/rooms";
        }
        model.addAttribute("user", user);
        model.addAttribute("room", room);
        model.addAttribute("checkIn", checkIn);
        model.addAttribute("checkOut", checkOut);
        return "reserve";
    }

    @PostMapping("/reserve")
    public String createReservation(@RequestParam String roomNumber,
                                    @RequestParam String checkIn,
                                    @RequestParam String checkOut,
                                    @RequestParam int guests,
                                    HttpSession session,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        Person user = (Person) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        try {
            LocalDate inDate = LocalDate.parse(checkIn);
            LocalDate outDate = LocalDate.parse(checkOut);
            Reservation created = reservationService.createReservation(user.getUserId(), roomNumber, inDate, outDate, guests);
            redirectAttributes.addFlashAttribute("success",
                    "Reservation " + created.getReservationId() + " confirmed! Total Price: LKR " + String.format("%.2f", created.getTotalPrice()));
            return "redirect:/my-reservations";
        } catch (Exception e) {
            model.addAttribute("user", user);
            model.addAttribute("room", roomService.findByRoomNumber(roomNumber));
            model.addAttribute("checkIn", checkIn);
            model.addAttribute("checkOut", checkOut);
            model.addAttribute("error", e.getMessage());
            return "reserve";
        }
    }

    @GetMapping("/my-reservations")
    public String myReservations(HttpSession session, Model model) {
        Person user = (Person) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        List<Reservation> reservations = reservationService.getReservationsByUser(user.getUserId());
        model.addAttribute("user", user);
        model.addAttribute("reservations", reservations);
        return "my-reservations";
    }

    @GetMapping("/reservations/edit/{id}")
    public String showEditPage(@PathVariable String id, HttpSession session, Model model) {
        Person user = (Person) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        Reservation reservation = reservationService.findById(id);
        if (reservation == null) {
            return "ADMIN".equalsIgnoreCase(user.getRole()) ? "redirect:/admin/dashboard" : "redirect:/my-reservations";
        }
        if (!"ADMIN".equalsIgnoreCase(user.getRole()) && !reservation.getUserId().equals(user.getUserId())) {
            return "redirect:/my-reservations";
        }
        model.addAttribute("user", user);
        model.addAttribute("reservation", reservation);
        model.addAttribute("rooms", roomService.getAllRooms());
        return "edit-reservation";
    }

    @PostMapping("/reservations/edit")
    public String updateReservation(@RequestParam String reservationId,
                                    @RequestParam String roomNumber,
                                    @RequestParam String checkIn,
                                    @RequestParam String checkOut,
                                    @RequestParam int guests,
                                    HttpSession session,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        Person user = (Person) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        try {
            LocalDate inDate = LocalDate.parse(checkIn);
            LocalDate outDate = LocalDate.parse(checkOut);
            reservationService.updateReservation(reservationId, roomNumber, inDate, outDate, guests);
            redirectAttributes.addFlashAttribute("success", "Reservation " + reservationId + " updated successfully!");
            return "ADMIN".equalsIgnoreCase(user.getRole()) ? "redirect:/admin/dashboard" : "redirect:/my-reservations";
        } catch (Exception e) {
            model.addAttribute("user", user);
            model.addAttribute("reservation", reservationService.findById(reservationId));
            model.addAttribute("rooms", roomService.getAllRooms());
            model.addAttribute("error", e.getMessage());
            return "edit-reservation";
        }
    }

    @PostMapping("/reservations/cancel/{id}")
    public String cancelReservation(@PathVariable String id,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        Person user = (Person) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        Reservation reservation = reservationService.findById(id);
        if (reservation != null && ("ADMIN".equalsIgnoreCase(user.getRole()) || reservation.getUserId().equals(user.getUserId()))) {
            reservationService.cancelReservation(id);
            redirectAttributes.addFlashAttribute("success", "Reservation " + id + " has been cancelled.");
        }
        return "ADMIN".equalsIgnoreCase(user.getRole()) ? "redirect:/admin/dashboard" : "redirect:/my-reservations";
    }
}