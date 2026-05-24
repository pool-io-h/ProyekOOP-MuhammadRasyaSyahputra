package com.netlabproyek.backend.config;

import com.netlabproyek.backend.entity.GameMode;
import com.netlabproyek.backend.repository.GameModeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final GameModeRepository gameModeRepository;

    @Override
    public void run(String... args) throws Exception {
        // Cek apakah database masih kosong
        if (gameModeRepository.count() == 0) {
            System.out.println("Memasukkan data master Game Modes ke database...");

            GameMode mode1 = new GameMode();
            mode1.setModeName("Original Survival");
            mode1.setDescription("Bertahan dari gelombang musuh standar.");
            mode1.setMultiplier(1.0f);

            GameMode mode2 = new GameMode();
            mode2.setModeName("Hardcore Survival");
            mode2.setDescription("Musuh lebih sulit, waktu jeda ditiadakan.");
            mode2.setMultiplier(1.5f);

            GameMode mode3 = new GameMode();
            mode3.setModeName("Extraction Rescue");
            mode3.setDescription("Selamatkan NPC sebanyak mungkin dalam waktu terbatas.");
            mode3.setMultiplier(2.0f);

            // Simpan ke PostgreSQL
            gameModeRepository.save(mode1);
            gameModeRepository.save(mode2);
            gameModeRepository.save(mode3);

            System.out.println("Data master berhasil disimpan!");
        }
    }
}