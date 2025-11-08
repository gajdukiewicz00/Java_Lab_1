package com.example.logger;

import com.example.logger.appenders.RollingFileAppender;
import com.example.logger.api.LogLevel;
import com.example.logger.api.LogRecord;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class RollingFileAppenderTest {
    @Test
    void rollsBySize() throws Exception {
        var app = new RollingFileAppender(Path.of("build/testlogs"), "roll", 4 * 1024, 2);
        for (int i=0;i<500;i++) {
            var rec = new LogRecord.Builder().level(LogLevel.INFO).message("line-"+i+" x".repeat(50)).build();
            app.append(rec);
        }
        assertDoesNotThrow(app::close);
    }
}
