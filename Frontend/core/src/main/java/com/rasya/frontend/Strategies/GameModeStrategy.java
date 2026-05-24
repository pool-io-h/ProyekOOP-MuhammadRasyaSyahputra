package com.rasya.frontend.Strategies;

public interface GameModeStrategy {
    int getInitialPlayerHealth();
    int getInitialHostageCount();
    float getEnemySpeedModifier();
    String getModeName();
    float getRampUpInterval();
}
