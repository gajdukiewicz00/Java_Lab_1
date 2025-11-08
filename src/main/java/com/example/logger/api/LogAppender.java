package com.example.logger.api;

import java.io.IOException;

public interface LogAppender extends AutoCloseable {
    void append(LogRecord record) throws IOException;
    @Override default void close() throws Exception { /* no-op */ }
}
