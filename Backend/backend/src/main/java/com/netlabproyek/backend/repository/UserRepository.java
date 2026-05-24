package com.netlabproyek.backend.repository;

import com.netlabproyek.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    // Spring Boot otomatis membuatkan query SQL hanya dari nama method ini!
    Optional<User> findByUsername(String username);
}