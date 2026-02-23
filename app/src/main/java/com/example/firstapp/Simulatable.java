package com.example.firstapp;

/**
 * 所有可模擬的實體共用介面
 */
public interface Simulatable {
    void step();
    boolean isAlive();
    float getFitness();
    void reset();
}
