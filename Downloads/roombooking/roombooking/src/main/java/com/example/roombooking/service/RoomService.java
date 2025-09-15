package com.example.roombooking.service;

import java.util.List;
import java.util.UUID;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.roombooking.entity.Room;
import com.example.roombooking.entity.Room.RoomType;
import com.example.roombooking.repository.RoomRepository;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String AVAILABLE_ROOMS_CACHE = "available_rooms";

    public RoomService(RoomRepository roomRepository, RedisTemplate<String, Object> redisTemplate) {
        this.roomRepository = roomRepository;
        this.redisTemplate = redisTemplate;
    }

    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    public List<Room> getAvailableRooms() {
        return roomRepository.findByIsAvailableTrue();
    }

    public List<Room> getAvailableRoomsByType(RoomType type) {
        return roomRepository.findByTypeAndIsAvailableTrue(type);
    }

    @Transactional
    public Room addRoom(Room room) {
        room.setAvailable(true);
        Room saved = roomRepository.save(room);
        redisTemplate.delete(AVAILABLE_ROOMS_CACHE); // invalidate cache
        return saved;
    }

    @Transactional
    public Room updateRoom(UUID id, Room updatedRoom) {
        Room existing = roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Room not found"));
        
        existing.setType(updatedRoom.getType());
        existing.setPrice(updatedRoom.getPrice());
        existing.setAvailable(updatedRoom.isAvailable());

        redisTemplate.delete(AVAILABLE_ROOMS_CACHE);
        return roomRepository.save(existing);
    }

    public void deleteRoom(UUID id) {
        roomRepository.deleteById(id);
        redisTemplate.delete(AVAILABLE_ROOMS_CACHE);
    }
}
