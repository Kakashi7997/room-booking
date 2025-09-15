package com.example.roombooking.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.roombooking.entity.Booking;
import com.example.roombooking.entity.Booking.BookingStatus;
import com.example.roombooking.entity.Room;
import com.example.roombooking.entity.User;
import com.example.roombooking.repository.BookingRepository;
import com.example.roombooking.repository.RoomRepository;
import com.example.roombooking.repository.UserRepository;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String AVAILABLE_ROOMS_CACHE = "available_rooms";

    public BookingService(BookingRepository bookingRepository,
                          RoomRepository roomRepository,
                          UserRepository userRepository,
                          RedisTemplate<String, Object> redisTemplate) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
        this.redisTemplate = redisTemplate;
    }

    
    public List<Room> getAvailableRooms() {
        List<Room> cached = (List<Room>) redisTemplate.opsForValue().get(AVAILABLE_ROOMS_CACHE);
        if (cached != null) {
            return cached;
        }

        List<Room> availableRooms = roomRepository.findByIsAvailableTrue();
        redisTemplate.opsForValue().set(AVAILABLE_ROOMS_CACHE, availableRooms);
        return availableRooms;
    }

    
    @Transactional
    public Booking bookRoom(UUID roomId, LocalDate bookingDate, String email) {
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

   
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        
        boolean alreadyBooked = bookingRepository
                .existsByRoomIdAndBookingDateAndStatus(roomId, bookingDate, BookingStatus.CONFIRMED);

        if (alreadyBooked || !room.isAvailable()) {
            throw new RuntimeException("Room already booked or unavailable");
        }

       
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setRoom(room);
        booking.setBookingDate(bookingDate);
        booking.setStatus(BookingStatus.CONFIRMED);

        Booking saved = bookingRepository.save(booking);

        
        room.setAvailable(false);
        roomRepository.save(room);
        redisTemplate.delete(AVAILABLE_ROOMS_CACHE);

        return saved;
    }

    
    public List<Booking> getBookingHistory(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return bookingRepository.findByUserId(user.getId());
    }
}
