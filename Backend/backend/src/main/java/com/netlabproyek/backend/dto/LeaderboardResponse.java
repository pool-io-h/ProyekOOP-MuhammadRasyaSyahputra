package com.netlabproyek.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class LeaderboardResponse {
    private String username;
    private String modeName;
    private Integer finalScore;
    private Integer survivalTime;
}