package com.example.logger;

import com.example.logger.api.LogLevel;
import com.example.logger.api.LogRecord;
import com.example.logger.filters.Filters;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FiltersTest {
    @Test
    void levelFilterWorks() {
        var rec = new LogRecord.Builder().level(LogLevel.WARN).message("x").build();
        assertTrue(Filters.levelAtLeast(LogLevel.INFO).test(rec));
        assertFalse(Filters.levelAtLeast(LogLevel.ERROR).test(rec));
    }

    @Test
    void regexFilterWorks() {
        var rec = new LogRecord.Builder().level(LogLevel.INFO).message("hello 123").build();
        assertTrue(Filters.messageMatches(".*\\d+").test(rec));
        assertFalse(Filters.messageMatches("^abc$").test(rec));
    }
}
