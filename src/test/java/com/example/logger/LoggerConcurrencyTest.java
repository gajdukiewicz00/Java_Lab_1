package com.example.logger;

import com.example.logger.api.*;
import com.example.logger.appenders.ConsoleAppender;
import com.example.logger.filters.Filters;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class LoggerConcurrencyTest {
    @Test
    void parallelLoggingDoesNotCrash() throws Exception {
        Logger logger = new Logger.Builder()
                .name("Test")
                .filter(Filters.levelAtLeast(LogLevel.DEBUG))
                .appenders(List.of(new ConsoleAppender()))
                .queueCapacity(10000)
                .build();

        int threads = 8, perThread = 2000;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        for (int t=0; t<threads; t++) {
            int tid = t;
            pool.submit(() -> {
                for (int i=0; i<perThread; i++) {
                    logger.debug("t"+tid+" i="+i);
                }
            });
        }
        pool.shutdown();
        assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));
        logger.close();
    }
}
