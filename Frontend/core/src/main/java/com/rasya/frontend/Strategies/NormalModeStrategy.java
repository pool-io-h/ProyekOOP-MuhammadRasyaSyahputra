package com.rasya.frontend.Strategies;

public class NormalModeStrategy implements GameModeStrategy {
    @Override public int getInitialPlayerHealth() { return 4; }
    @Override public int getInitialHostageCount() { return 3; }
    @Override public float getEnemySpeedModifier() { return 1.0f; } // Kecepatan normal
    @Override public String getModeName() { return "NORMAL"; }
    @Override public float getRampUpInterval() { return 60f; } // Semakin susah setiap 1 menit
}
