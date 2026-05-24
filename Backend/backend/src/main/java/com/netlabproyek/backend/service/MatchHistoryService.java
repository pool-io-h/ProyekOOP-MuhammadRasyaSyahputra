package com.netlabproyek.backend.service;

import com.netlabproyek.backend.dto.LeaderboardResponse;
import com.netlabproyek.backend.dto.MatchHistoryRequest;
import com.netlabproyek.backend.entity.GameMode;
import com.netlabproyek.backend.entity.MatchHistory;
import com.netlabproyek.backend.entity.User;
import com.netlabproyek.backend.repository.GameModeRepository;
import com.netlabproyek.backend.repository.MatchHistoryRepository;
import com.netlabproyek.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MatchHistoryService {

    private final MatchHistoryRepository matchHistoryRepository;
    private final UserRepository userRepository;
    private final GameModeRepository gameModeRepository;

    public String saveMatch(MatchHistoryRequest request) {
        // 1. Validasi keberadaan User (Pemain)
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan!"));

        // 2. Validasi keberadaan Game Mode
        GameMode gameMode = gameModeRepository.findById(request.getModeId())
                .orElseThrow(() -> new RuntimeException("Game Mode tidak valid!"));

        // 3. Rakit entitas MatchHistory
        MatchHistory match = new MatchHistory();
        match.setUser(user);
        match.setGameMode(gameMode);
        match.setFinalScore(request.getFinalScore());
        match.setRescuedCount(request.getRescuedCount());
        match.setSurvivalTime(request.getSurvivalTime());

        // 4. Simpan ke database
        matchHistoryRepository.save(match);

        return "Data riwayat pertandingan berhasil disimpan!";
    }

    public List<LeaderboardResponse> getLeaderboard() {
        List<MatchHistory> topMatches = matchHistoryRepository.findTop10ByOrderByFinalScoreDesc();

        // Mengubah Entity MatchHistory menjadi DTO LeaderboardResponse
        return topMatches.stream()
                .map(match -> new LeaderboardResponse(
                        match.getUser().getUsername(),
                        match.getGameMode().getModeName(),
                        match.getFinalScore(),
                        match.getSurvivalTime()
                ))
                .collect(Collectors.toList());
    }

}