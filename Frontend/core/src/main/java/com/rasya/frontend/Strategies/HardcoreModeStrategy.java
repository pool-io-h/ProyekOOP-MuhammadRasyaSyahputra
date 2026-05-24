package com.rasya.frontend.Strategies;

public class HardcoreModeStrategy implements GameModeStrategy {
    @Override public int getInitialPlayerHealth() { return 1; } // 1 HP Langsung Mati!
    @Override public int getInitialHostageCount() { return 3; }
    @Override public float getEnemySpeedModifier() { return 1.5f; } // Musuh jauh lebih cepat
    @Override public String getModeName() { return "HARDCORE"; }
    @Override public float getRampUpInterval() { return 30f; } // Semakin susah setiap 30 detik!
}
