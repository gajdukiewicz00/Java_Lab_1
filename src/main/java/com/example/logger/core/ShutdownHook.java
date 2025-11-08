package com.example.logger.core;

import com.example.logger.api.Logger;

public final class ShutdownHook {
    private ShutdownHook() {}
    public static void install(Logger logger) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try { logger.close(); } catch (Exception ignored) {}
        }, "logger-shutdown"));
    }
}
