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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicBoolean;

public final class RollingFileAppender implements LogAppender {
    private final Path baseDir;
    private final String baseName; // без расширения
    private final long maxBytes;
    private final int retain;
    private final LogFormatter formatter;
    private BufferedWriter writer;
    private Path currentFile;
    private long currentSize;
    private final AtomicBoolean closed = new AtomicBoolean(false);
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    public RollingFileAppender(Path baseDir, String baseName, long maxBytes, int retain) throws IOException {
        this(baseDir, baseName, maxBytes, retain, new PatternFormatter());
    }

    public RollingFileAppender(Path baseDir, String baseName, long maxBytes, int retain, LogFormatter f) throws IOException {
        this.baseDir = baseDir;
        this.baseName = baseName;
        this.maxBytes = maxBytes;
        this.retain = retain;
        this.formatter = f;
        IoUtils.ensureDir(baseDir);
        rollIfNeeded(true);
    }

    private void rollIfNeeded(boolean first) throws IOException {
        if (first || currentSize >= maxBytes) {
            if (!first) {
                writer.flush(); writer.close();
            }
            String ts = TS.format(LocalDateTime.now());
            currentFile = baseDir.resolve(baseName + "-" + ts + ".log");
            writer = Files.newBufferedWriter(currentFile, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            currentSize = Files.exists(currentFile) ? Files.size(currentFile) : 0L;
            IoUtils.cleanupOldFiles(baseDir, baseName, retain);
        }
    }

    @Override
    public synchronized void append(LogRecord r) throws IOException {
        String line = formatter.format(r) + System.lineSeparator();
        String stack = r.getError() != null ? StackTraceUtils.toString(r.getError()) + System.lineSeparator() : "";
        long add = line.getBytes(StandardCharsets.UTF_8).length + stack.getBytes(StandardCharsets.UTF_8).length;
        if (currentSize + add >= maxBytes) {
            rollIfNeeded(false);
        }
        writer.write(line);
        if (!stack.isEmpty()) writer.write(stack);
        currentSize += add;
        writer.flush(); // можно буферизовать по таймеру, но оставим проще
    }

    @Override
    public void close() throws Exception {
        if (closed.compareAndSet(false, true)) {
            synchronized (this) {
                writer.flush(); writer.close();
            }
        }
    }
}
