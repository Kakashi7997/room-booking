package com.example.roombooking.controller;

import com.example.roombooking.entity.Booking;
import com.example.roombooking.entity.Room;
import com.example.roombooking.service.BookingService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    
    @GetMapping("/available-rooms")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<Room>> getAvailableRooms() {
        List<Room> rooms = bookingService.getAvailableRooms();
        return ResponseEntity.ok(rooms);
    }

    
    @PostMapping("/book")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Booking> bookRoom(@RequestParam UUID roomId,
                                            @RequestParam String bookingDate,
                                            Principal principal) {
        Booking booking = bookingService.bookRoom(
                roomId,
                LocalDate.parse(bookingDate),
                principal.getName() // fetch email from authenticated user
        );
        return ResponseEntity.ok(booking);
    }

   
    @GetMapping("/history")
    public ResponseEntity<List<Booking>> getBookingHistory(Principal principal) {
        List<Booking> history = bookingService.getBookingHistory(principal.getName());
        return ResponseEntity.ok(history);
    }
}
