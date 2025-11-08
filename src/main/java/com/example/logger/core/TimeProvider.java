package com.example.logger.core;

import java.time.Instant;

@FunctionalInterface
public interface TimeProvider {
    Instant now();
    static TimeProvider system(){ return Instant::now; }
}
