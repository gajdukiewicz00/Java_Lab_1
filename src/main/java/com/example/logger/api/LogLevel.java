package com.example.logger.api;

public enum LogLevel {
    TRACE(0), DEBUG(10), INFO(20), WARN(30), ERROR(40);
    private final int weight;
    LogLevel(int weight) { this.weight = weight; }
    public boolean isEnabledAt(LogLevel threshold) { return this.weight >= threshold.weight; }
}
