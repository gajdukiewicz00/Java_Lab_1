package com.example.logger.api;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

public final class LogRecord {
    private final Instant timestamp;
    private final LogLevel level;
    private final String threadName;
    private final String loggerName;
    private final String message;
    private final Throwable error;
    private final Map<String, String> mdc;

    private LogRecord(Builder b) {
        this.timestamp = b.timestamp == null ? Instant.now() : b.timestamp;
        this.level = Objects.requireNonNull(b.level, "level");
        this.threadName = b.threadName == null ? Thread.currentThread().getName() : b.threadName;
        this.loggerName = b.loggerName == null ? "Logger" : b.loggerName;
        this.message = b.message == null ? "" : b.message;
        this.error = b.error;
        this.mdc = b.mdc == null ? Collections.emptyMap() : Map.copyOf(b.mdc);
    }

    public Instant getTimestamp() { return timestamp; }
    public LogLevel getLevel() { return level; }
    public String getThreadName() { return threadName; }
    public String getLoggerName() { return loggerName; }
    public String getMessage() { return message; }
    public Throwable getError() { return error; }
    public Map<String, String> getMdc() { return mdc; }

    public static class Builder {
        private Instant timestamp;
        private LogLevel level;
        private String threadName;
        private String loggerName;
        private String message;
        private Throwable error;
        private Map<String,String> mdc;

        public Builder timestamp(Instant v){ this.timestamp=v; return this; }
        public Builder level(LogLevel v){ this.level=v; return this; }
        public Builder threadName(String v){ this.threadName=v; return this; }
        public Builder logger(String v){ this.loggerName=v; return this; }
        public Builder message(String v){ this.message=v; return this; }
        public Builder error(Throwable v){ this.error=v; return this; }
        public Builder mdc(Map<String,String> v){ this.mdc=v; return this; }
        public LogRecord build(){ return new LogRecord(this); }
    }
}
