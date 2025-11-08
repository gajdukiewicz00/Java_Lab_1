package com.example.logger.filters;

import com.example.logger.api.LogFilter;
import com.example.logger.api.LogRecord;

public final class RegexMessageFilter implements LogFilter {
    private final String regex;
    public RegexMessageFilter(String regex){ this.regex = regex; }
    @Override public boolean test(LogRecord r) {
        String m = r.getMessage();
        return m != null && m.matches(regex);
    }
}
