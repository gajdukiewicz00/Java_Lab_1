package com.example.logger.formatters;

import com.example.logger.api.LogFormatter;
import com.example.logger.api.LogRecord;

import java.time.format.DateTimeFormatter;
import java.util.Map;

public final class PatternFormatter implements LogFormatter {
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_INSTANT;
    private final String pattern;

    public PatternFormatter() { this("{ts} {lvl} [{thread}] {logger} - {msg}"); }
    public PatternFormatter(String pattern){ this.pattern = pattern; }

    @Override
    public String format(LogRecord r) {
        String s = pattern
                .replace("{ts}", ISO.format(r.getTimestamp()))
                .replace("{lvl}", String.valueOf(r.getLevel()))
                .replace("{thread}", r.getThreadName())
                .replace("{logger}", r.getLoggerName())
                .replace("{msg}", r.getMessage() == null ? "" : r.getMessage());
        if (!r.getMdc().isEmpty()) {
            s += " " + formatMdc(r.getMdc());
        }
        return s;
    }

    private String formatMdc(Map<String,String> mdc) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (var e : mdc.entrySet()) {
            if (!first) sb.append(", ");
            first = false;
            sb.append(e.getKey()).append("=").append(e.getValue());
        }
        return sb.append("}").toString();
    }
}
