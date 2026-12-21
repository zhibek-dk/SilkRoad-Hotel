package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.service.*;

import com.example.demo.service.ReservationService.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.http.HttpStatus;
import jakarta.validation.ConstraintViolationException;
import java.time.LocalDate;
import java.util.List;

@RestController

public class HotelRoomController {
    private final HotelRoomService hotel;
    private final ReservationService reservations;

    public HotelRoomController(HotelRoomService hotel, ReservationService reservations) {
        this.hotel = hotel;
        this.reservations = reservations;
    }

    @GetMapping("/api/token")
    public String token(CsrfToken token) { return token.getToken(); }

    @GetMapping("/api/rooms")
    public List<HotelRoom> rooms(@RequestParam LocalDate arrival, @RequestParam LocalDate departure,
                            @RequestParam int party) {
        return hotel.available(arrival, departure, party);
    }

    @GetMapping("/api/extras")
    public List<Extra> extras() { return reservations.extras(); }

    @PostMapping("/api/bookings")
    public Receipt book(@RequestBody Stay stay) { return reservations.reserve(stay); }

    @GetMapping("/api/admin/bookings")
    public List<Reservation> bookings() { return reservations.history(); }

    @PutMapping("/api/admin/bookings/{id}/cancel")
    public void cancel(@PathVariable long id) { reservations.cancel(id); }

    @GetMapping("/rooms")
    public List<HotelRoom> getAllRooms() { return hotel.getAllRooms(); }

    @GetMapping("/rooms/{roomNumber}")
    public HotelRoom getRoomById(@PathVariable int roomNumber) {
        return hotel.getRoomById(roomNumber);
    }

    @PostMapping("/rooms")
    public HotelRoom addRoom(@RequestBody HotelRoom room) { return hotel.addRoom(room); }

    @PutMapping("/rooms/{roomNumber}")
    public void updateRoom(@PathVariable int roomNumber, @RequestBody HotelRoom room) {
        hotel.updateRoom(roomNumber, room);
    }

    @PutMapping("/rooms/{roomNumber}/clean")
    public void setClean(@PathVariable int roomNumber, @RequestParam boolean clean) {
        hotel.setClean(roomNumber, clean);
    }

    @DeleteMapping("/rooms/{roomNumber}")
    public void deleteRoom(@PathVariable int roomNumber) { hotel.deleteRoom(roomNumber); }

    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String conflict() { return "Check room constraints and linked reservations."; }

    @ExceptionHandler(HotelException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String error(HotelException ex) { return ex.getMessage(); }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String invalid() { return "Check the required fields, phone and positive amounts."; }
}
