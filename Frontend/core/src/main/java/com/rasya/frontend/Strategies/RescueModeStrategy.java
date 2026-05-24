package com.rasya.frontend.Strategies;

public class RescueModeStrategy implements GameModeStrategy {
    @Override public int getInitialPlayerHealth() { return 4; }
    @Override public int getInitialHostageCount() { return 8; } // Target sandera melimpah
    @Override public float getEnemySpeedModifier() { return 0.85f; } // Musuh sedikit lambat agar adil
    @Override public String getModeName() { return "RESCUE"; }
    @Override
    public float getRampUpInterval() { return 45f; } // Semakin susah setiap 45 detik
}
