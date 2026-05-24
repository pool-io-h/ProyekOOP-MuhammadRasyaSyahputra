package com.netlabproyek.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "game_modes")
@Getter
@Setter
@NoArgsConstructor
public class GameMode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mode_id", updatable = false, nullable = false)
    private Integer modeId;

    @Column(name = "mode_name", nullable = false, unique = true)
    private String modeName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "multiplier", nullable = false)
    private Float multiplier = 1.0f;
}