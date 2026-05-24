package com.netlabproyek.backend.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

@Getter
@Setter
public class MatchHistoryRequest {
    // ID untuk relasi tabel
    private UUID userId;
    private Integer modeId;

    // Data statistik permainan
    private Integer finalScore;
    private Integer rescuedCount;
    private Integer survivalTime; // Dalam detik
}