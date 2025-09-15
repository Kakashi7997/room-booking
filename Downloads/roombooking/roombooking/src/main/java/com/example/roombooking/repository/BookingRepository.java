package com.example.roombooking.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.roombooking.entity.Booking;
import com.example.roombooking.entity.Booking.BookingStatus;

@Repository
public interface BookingRepository extends JpaRepository<Booking, UUID> {

 
    List<Booking> findByUserId(UUID userId);

 
    List<Booking> findByBookingDate(LocalDate bookingDate);


    boolean existsByRoomIdAndBookingDateAndStatus(UUID roomId, LocalDate bookingDate, BookingStatus status);

    List<Booking> findByUserIdAndStatus(UUID userId, BookingStatus status);
}
