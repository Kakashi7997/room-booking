package com.example.roombooking.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.roombooking.entity.Room;
import com.example.roombooking.entity.Room.RoomType;

@Repository
public interface RoomRepository extends JpaRepository<Room, UUID> {
   
	List<Room> findByIsAvailableTrue();

    
    List<Room> findByTypeAndIsAvailableTrue(RoomType type);
}
