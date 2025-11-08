package com.example.logger.filters;

import com.example.logger.api.LogFilter;
import com.example.logger.api.LogLevel;
import com.example.logger.api.LogRecord;

public final class LevelFilter implements LogFilter {
    private final LogLevel min;
    public LevelFilter(LogLevel min){ this.min = min; }
    @Override public boolean test(LogRecord r) { return r.getLevel().isEnabledAt(min); }
}
