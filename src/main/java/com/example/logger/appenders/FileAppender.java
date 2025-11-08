package com.example.logger.appenders;

import com.example.logger.api.LogAppender;
import com.example.logger.api.LogFormatter;
import com.example.logger.api.LogRecord;
import com.example.logger.formatters.PatternFormatter;
import com.example.logger.util.IoUtils;
import com.example.logger.util.StackTraceUtils;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public final class FileAppender implements LogAppender {
    private final LogFormatter formatter;
    private final BufferedWriter writer;
    private final ScheduledThreadPoolExecutor flusher = new ScheduledThreadPoolExecutor(1);
    private final AtomicBoolean closed = new AtomicBoolean(false);

    public FileAppender(Path file) throws IOException { this(file, new PatternFormatter(), 500); }

    public FileAppender(Path file, LogFormatter formatter, int flushMillis) throws IOException {
        this.formatter = formatter;
        IoUtils.ensureDir(file.getParent());
        this.writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        flusher.setRemoveOnCancelPolicy(true);
        flusher.scheduleAtFixedRate(this::flushQuiet, flushMillis, flushMillis, TimeUnit.MILLISECONDS);
    }

    private void flushQuiet() {
        synchronized (writer) {
            try { writer.flush(); } catch (IOException ignored) {}
        }
    }

    @Override
    public void append(LogRecord r) throws IOException {
        String line = formatter.format(r);
        synchronized (writer) {
            writer.write(line);
            writer.newLine();
            if (r.getError() != null) {
                writer.write(StackTraceUtils.toString(r.getError()));
            }
        }
    }

    @Override
    public void close() throws Exception {
        if (closed.compareAndSet(false, true)) {
            flusher.shutdownNow();
            synchronized (writer) {
                writer.flush();
                writer.close();
            }
        }
    }
}
