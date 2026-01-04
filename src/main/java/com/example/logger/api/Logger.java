package com.example.logger.api;

import com.example.logger.core.AsyncDispatcher;
import com.example.logger.core.OverflowPolicy;
import com.example.logger.core.ShutdownHook;
import com.example.logger.core.TimeProvider;
import com.example.logger.filters.Filters;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

public final class Logger implements AutoCloseable {
    private static volatile Logger INSTANCE;

    /**
     * Инициализирует Singleton логгера.
     * Метод можно вызвать только один раз и только до первого вызова getInstance().
     */
    public static void init(Builder builder) {
        if (INSTANCE != null) {
            throw new IllegalStateException("Logger already initialized");
        }
        synchronized (Logger.class) {
            if (INSTANCE != null) {
                throw new IllegalStateException("Logger already initialized");
            }
            INSTANCE = builder.build();
        }
    }

    public static Logger getInstance() {
        Logger ref = INSTANCE;
        if (ref == null) {
            synchronized (Logger.class) {
                ref = INSTANCE;
                if (ref == null) {
                    // По умолчанию пишем в консоль, чтобы лог не терялся
                    INSTANCE = ref = new Builder()
                            .appenders(List.of(new com.example.logger.appenders.ConsoleAppender()))
                            .build();
                }
            }
        }
        return ref;
    }

    // ---------- Builder ----------
    public static final class Builder {
        private String loggerName = "App";
        private LogFilter globalFilter = Filters.levelAtLeast(LogLevel.INFO);
        private List<LogAppender> appenders = List.of();
        private int queueCapacity = 10_000;
        private OverflowPolicy overflowPolicy = OverflowPolicy.DROP_OLDEST;
        private boolean installShutdownHook = true;
        private TimeProvider timeProvider = TimeProvider.system();

        public Builder name(String v) {
            this.loggerName = v;
            return this;
        }

        public Builder filter(LogFilter f) {
            this.globalFilter = f;
            return this;
        }

        public Builder appenders(List<LogAppender> v) {
            this.appenders = List.copyOf(v);
            return this;
        }

        public Builder queueCapacity(int v) {
            this.queueCapacity = v;
            return this;
        }

        public Builder overflow(OverflowPolicy p) {
            this.overflowPolicy = p;
            return this;
        }

        public Builder shutdownHook(boolean v) {
            this.installShutdownHook = v;
            return this;
        }

        public Builder timeProvider(TimeProvider tp) {
            this.timeProvider = tp;
            return this;
        }

        public Logger build() {
            return new Logger(this);
        }
    }

    private final String loggerName;
    private final LogFilter globalFilter;
    private final List<LogAppender> appenders;
    private final BlockingQueue<LogRecord> queue;
    private final AsyncDispatcher dispatcher;
    private final AtomicBoolean closed = new AtomicBoolean(false);
    private final TimeProvider timeProvider;

    private Logger(Builder b) {
        this.loggerName = b.loggerName;
        this.globalFilter = b.globalFilter == null ? Filters.ACCEPT_ALL : b.globalFilter;
        this.appenders = List.copyOf(b.appenders);
        this.queue = new ArrayBlockingQueue<>(b.queueCapacity);
        this.timeProvider = Objects.requireNonNull(b.timeProvider);

        this.dispatcher = new AsyncDispatcher(queue, appenders, b.overflowPolicy);
        this.dispatcher.start();

        if (b.installShutdownHook) {
            ShutdownHook.install(this);
        }
    }

    private LogRecord buildRecord(LogLevel level, String message, Throwable error) {
        return new LogRecord.Builder()
                .level(level)
                .logger(loggerName)
                .message(message)
                .error(error)
                .timestamp(timeProvider.now())
                .build();
    }

    private LogRecord buildProbe(LogLevel level, String message) {
        return new LogRecord.Builder().level(level).logger(loggerName).message(message).build();
    }

    // --------- API ----------
    public void log(String message) {
        log(LogLevel.INFO, message, null, null);
    }

    public void log(String message, LogFilter filter) {
        log(LogLevel.INFO, message, null, filter);
    }

    public void log(LogLevel level, String message) {
        log(level, message, null, null);
    }

    public void log(LogLevel level, String message, Throwable error) {
        log(level, message, error, null);
    }

    public void log(LogLevel level, String message, LogFilter extraFilter) {
        log(level, message, null, extraFilter);
    }

    public void log(LogLevel level, String message, Throwable error, LogFilter extraFilter) {
        Objects.requireNonNull(level, "level");
        if (!globalFilter.test(buildProbe(level, message)))
            return;
        if (extraFilter != null && !extraFilter.test(buildProbe(level, message)))
            return;
        dispatcher.enqueue(buildRecord(level, message, error));
    }

    public void trace(String m) {
        log(LogLevel.TRACE, m);
    }

    public void debug(String m) {
        log(LogLevel.DEBUG, m);
    }

    public void info(String m) {
        log(LogLevel.INFO, m);
    }

    public void warn(String m) {
        log(LogLevel.WARN, m);
    }

    public void error(String m) {
        log(LogLevel.ERROR, m);
    }

    public void error(String m, Throwable t) {
        log(LogLevel.ERROR, m, t);
    }

    @Override
    public void close() {
        if (closed.compareAndSet(false, true)) {
            dispatcher.close();
        }
    }
}
