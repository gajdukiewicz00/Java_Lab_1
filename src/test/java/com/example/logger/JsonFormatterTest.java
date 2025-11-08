package com.example.logger;

import com.example.logger.api.LogLevel;
import com.example.logger.api.LogRecord;
import com.example.logger.formatters.JsonFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class JsonFormatterTest {
    @Test
    void producesJson() {
        var rec = new LogRecord.Builder().level(LogLevel.INFO).message("hi").build();
        String json = new JsonFormatter().format(rec);
        assertTrue(json.contains("\"message\":\"hi\""));
        assertTrue(json.contains("\"level\":\"INFO\""));
    }
}
