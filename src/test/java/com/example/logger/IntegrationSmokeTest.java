package com.example.logger;

import com.example.logger.api.*;
import com.example.logger.appenders.ConsoleAppender;
import com.example.logger.appenders.FileAppender;
import com.example.logger.filters.Filters;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class IntegrationSmokeTest {
    @Test
    void endToEnd() throws Exception {
        Logger log = new Logger.Builder()
                .name("IT")
                .filter(Filters.levelAtLeast(LogLevel.INFO))
                .appenders(List.of(
                        new ConsoleAppender(),
                        new FileAppender(Path.of("build/it.log"))
                ))
                .queueCapacity(1000)
                .build();

        log.info("start");
        log.warn("warn");
        log.error("err", new IllegalArgumentException("boom"));
        assertDoesNotThrow(log::close);
    }
}
