package com.netlabproyek.backend.repository;

import com.netlabproyek.backend.entity.MatchHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.List;

@Repository
public interface MatchHistoryRepository extends JpaRepository<MatchHistory, UUID> {

    List<MatchHistory> findTop10ByOrderByFinalScoreDesc();
}