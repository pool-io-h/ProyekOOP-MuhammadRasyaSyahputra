package com.netlabproyek.backend.repository;

import com.netlabproyek.backend.entity.GameMode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GameModeRepository extends JpaRepository<GameMode, Integer> {
    boolean existsByModeName(String modeName);
}