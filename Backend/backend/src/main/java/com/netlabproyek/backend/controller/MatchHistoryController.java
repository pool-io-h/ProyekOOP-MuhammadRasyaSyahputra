package com.netlabproyek.backend.controller;

import com.netlabproyek.backend.dto.LeaderboardResponse;
import com.netlabproyek.backend.dto.MatchHistoryRequest;
import com.netlabproyek.backend.service.MatchHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchHistoryController {

    private final MatchHistoryService matchHistoryService;

    @PostMapping
    public ResponseEntity<String> saveMatchRecord(@RequestBody MatchHistoryRequest request) {
        try {
            String response = matchHistoryService.saveMatch(request);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<List<LeaderboardResponse>> getLeaderboard() {
        List<LeaderboardResponse> leaderboard = matchHistoryService.getLeaderboard();
        // Mengembalikan status 200 OK beserta list datanya
        return ResponseEntity.ok(leaderboard);
    }
}