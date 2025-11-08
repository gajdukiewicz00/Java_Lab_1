package com.example.logger.filters;

import com.example.logger.api.LogFilter;
import com.example.logger.api.LogLevel;
import com.example.logger.api.LogRecord;

public final class Filters {
    private Filters(){}

    public static final LogFilter ACCEPT_ALL = r -> true;

    public static LogFilter levelAtLeast(LogLevel min) {
        return r -> r.getLevel().isEnabledAt(min);
    }

    public static LogFilter messageMatches(String regex) {
        return r -> r.getMessage() != null && r.getMessage().matches(regex);
    }

    public static LogFilter and(LogFilter... filters) {
        return r -> {
            for (LogFilter f : filters) if (!f.test(r)) return false;
            return true;
        };
    }

    public static LogFilter or(LogFilter... filters) {
        return r -> {
            for (LogFilter f : filters) if (f.test(r)) return true;
            return false;
        };
    }

    public static LogFilter not(LogFilter f) { return r -> !f.test(r); }
}
