package com.example.logger.demo;

import com.example.logger.api.*;
import com.example.logger.appenders.ConsoleAppender;
import com.example.logger.appenders.FileAppender;
import com.example.logger.appenders.RollingFileAppender;
import com.example.logger.filters.Filters;
import com.example.logger.formatters.JsonFormatter;
import com.example.logger.formatters.PatternFormatter;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class DemoMain {
    public static void main(String[] args) throws Exception {
        Logger custom = new Logger.Builder()
                .name("MyService")
                .filter(Filters.levelAtLeast(LogLevel.DEBUG))
                .appenders(List.of(
                        new ConsoleAppender(new PatternFormatter("{ts} {lvl} [{thread}] {logger} - {msg}")),
                        new FileAppender(Path.of("logs/app.log"), new JsonFormatter(), 500),
                        new RollingFileAppender(Path.of("logs"), "app", 256 * 1024, 3, new PatternFormatter())
                ))
                .queueCapacity(5000)
                .overflow(com.example.logger.core.OverflowPolicy.DROP_OLDEST)
                .build();

        // Присваиваем singleton до первого getInstance()
        var field = Logger.class.getDeclaredField("INSTANCE");
        field.setAccessible(true);
        field.set(null, custom);

        Logger log = Logger.getInstance();
        log.info("App started");

        var pool = Executors.newFixedThreadPool(4);
        for (int i = 0; i < 1000; i++) {
            int n = i;
            pool.submit(() -> Logger.getInstance().debug("Task " + n));
        }
        pool.shutdown();
        pool.awaitTermination(2, TimeUnit.SECONDS);

        try { throw new IllegalStateException("Boom"); }
        catch (Exception e) { log.error("Error happened", e); }

        log.close();
        System.out.println("Demo finished.");
    }
}
