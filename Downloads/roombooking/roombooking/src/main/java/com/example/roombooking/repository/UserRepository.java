package com.example.roombooking.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.roombooking.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
  
	Optional<User> findByUsername(String username);
    
    boolean existsByEmail(String email);


	Optional<User> findByEmail(String email);

}
