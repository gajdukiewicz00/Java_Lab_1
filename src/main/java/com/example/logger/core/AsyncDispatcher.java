package com.example.logger.core;

import com.example.logger.api.LogAppender;
import com.example.logger.api.LogRecord;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public final class AsyncDispatcher implements AutoCloseable {
    private final BlockingQueue<LogRecord> queue;
    private final List<LogAppender> appenders;
    private final OverflowPolicy policy;
    private final AtomicBoolean running = new AtomicBoolean(true);
    private final Thread worker;

    public AsyncDispatcher(BlockingQueue<LogRecord> queue, List<LogAppender> appenders, OverflowPolicy policy) {
        this.queue = Objects.requireNonNull(queue);
        this.appenders = List.copyOf(appenders);
        this.policy = policy == null ? OverflowPolicy.DROP_OLDEST : policy;
        this.worker = new Thread(this::loop, "logger-worker");
        this.worker.setDaemon(true);
    }

    public void start() { worker.start(); }

    public void enqueue(LogRecord rec) {
        if (rec == null) return;
        boolean ok = queue.offer(rec);
        if (!ok) {
            switch (policy) {
                case BLOCK -> {
                    try { queue.put(rec); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                }
                case DROP_NEW -> { /* skip */ }
                case DROP_OLDEST -> { queue.poll(); queue.offer(rec); }
            }
        }
    }

    private void loop() {
        while (running.get() || !queue.isEmpty()) {
            try {
                LogRecord r = queue.poll(250, TimeUnit.MILLISECONDS);
                if (r == null) continue;
                for (LogAppender a : appenders) {
                    try { a.append(r); } catch (IOException ioe) { ioe.printStackTrace(System.err); }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        // drain
        LogRecord r;
        while ((r = queue.poll()) != null) {
            for (LogAppender a : appenders) {
                try { a.append(r); } catch (IOException ioe) { ioe.printStackTrace(System.err); }
            }
        }
        // close appenders
        for (LogAppender a : appenders) {
            try { a.close(); } catch (Exception ignored) {}
        }
    }

    @Override
    public void close() {
        if (running.compareAndSet(true, false)) {
            try { worker.join(2000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
    }
}
