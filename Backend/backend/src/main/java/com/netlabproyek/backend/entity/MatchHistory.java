package com.netlabproyek.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "match_histories")
@Getter
@Setter
@NoArgsConstructor
public class MatchHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "match_id", updatable = false, nullable = false)
    private UUID matchId;

    // Relasi Many-to-One ke tabel users
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Relasi Many-to-One ke tabel game_modes
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mode_id", nullable = false)
    private GameMode gameMode;

    @Column(name = "final_score", nullable = false)
    private Integer finalScore;

    @Column(name = "rescued_count", nullable = false)
    private Integer rescuedCount = 0;

    @Column(name = "survival_time", nullable = false)
    private Integer survivalTime;

    @CreationTimestamp
    @Column(name = "played_at", nullable = false, updatable = false)
    private LocalDateTime playedAt;
}