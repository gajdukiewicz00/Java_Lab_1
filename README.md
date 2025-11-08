# Thread-Safe Logger

A lightweight, high-performance, thread-safe logging system for Java applications. Implements a Singleton pattern with asynchronous dispatch, filtering, Appender/Formatter pattern, file rotation, and backpressure queue policies.

## 🚀 Features

- ✅ **Singleton Pattern** - `Logger.getInstance()` with lazy initialization (volatile + Double-Checked Locking)
- ✅ **Thread-Safe** - Asynchronous queue with single worker thread for lock-free logging
- ✅ **Filters** - By level, regex, and logical composition (AND, OR, NOT)
- ✅ **Formatters** - Text pattern (`{ts} {lvl} [{thread}] {logger} - {msg}`) or JSON
- ✅ **Appenders** - Console, File, RollingFile (by size/date), optional HTTP
- ✅ **Backpressure** - Queue overflow policies: `BLOCK`, `DROP_NEW`, `DROP_OLDEST`
- ✅ **Graceful Shutdown** - `close()` flushes pending logs; shutdown hook included
- ✅ **Unit-Tested** - Concurrency, filters, appenders, integration tests

## 🧱 Project Structure

```
logger/
├── pom.xml
├── README.md
├── src/
│   ├── main/java/com/example/logger/
│   │   ├── api/              # Core API interfaces
│   │   │   ├── Logger.java
│   │   │   ├── LogLevel.java
│   │   │   ├── LogRecord.java
│   │   │   ├── LogFilter.java
│   │   │   ├── LogAppender.java
│   │   │   └── LogFormatter.java
│   │   ├── core/             # Core implementation
│   │   │   ├── AsyncDispatcher.java
│   │   │   ├── OverflowPolicy.java
│   │   │   ├── ShutdownHook.java
│   │   │   └── TimeProvider.java
│   │   ├── filters/          # Filter implementations
│   │   │   ├── Filters.java
│   │   │   ├── LevelFilter.java
│   │   │   └── RegexMessageFilter.java
│   │   ├── appenders/        # Appender implementations
│   │   │   ├── ConsoleAppender.java
│   │   │   ├── FileAppender.java
│   │   │   ├── RollingFileAppender.java
│   │   │   └── HttpAppender.java
│   │   ├── formatters/       # Formatter implementations
│   │   │   ├── PatternFormatter.java
│   │   │   └── JsonFormatter.java
│   │   ├── util/             # Utility classes
│   │   │   ├── IoUtils.java
│   │   │   └── StackTraceUtils.java
│   │   └── demo/             # Demo application
│   │       └── DemoMain.java
│   └── test/java/com/example/logger/
│       ├── LoggerConcurrencyTest.java
│       ├── FiltersTest.java
│       ├── RollingFileAppenderTest.java
│       ├── JsonFormatterTest.java
│       └── IntegrationSmokeTest.java
```

## ⚙️ Requirements

- **Java 17+**
- **Maven 3.8+**

## 🏗️ Build & Run

### Build and run tests
```bash
mvn clean verify
```

### Build only
```bash
mvn -q -DskipTests package
```

The artifact will be created at:
```
target/logger-1.0.0.jar
```

### Run demo
```bash
mvn exec:java
# or
java -cp target/logger-1.0.0.jar com.example.logger.demo.DemoMain
```

### Add as Maven dependency
```xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>logger</artifactId>
    <version>1.0.0</version>
</dependency>
```

## ⚡ Quick Start

```java
import com.example.logger.api.*;
import com.example.logger.appenders.*;
import com.example.logger.formatters.*;
import com.example.logger.filters.*;
import com.example.logger.core.OverflowPolicy;
import java.nio.file.Path;
import java.util.List;

public class MyService {
    public static void main(String[] args) throws Exception {
        // Configure logger with Builder pattern
        Logger logger = new Logger.Builder()
                .name("MyService")
                .filter(Filters.levelAtLeast(LogLevel.DEBUG))
                .appenders(List.of(
                        new ConsoleAppender(new PatternFormatter("{ts} {lvl} [{thread}] {logger} - {msg}")),
                        new FileAppender(Path.of("logs/app.log"), new JsonFormatter(), 500),
                        new RollingFileAppender(Path.of("logs"), "app", 256 * 1024, 3, new PatternFormatter())
                ))
                .queueCapacity(5000)
                .overflow(OverflowPolicy.DROP_OLDEST)
                .build();

        // Set as singleton instance (before first getInstance() call)
        var field = Logger.class.getDeclaredField("INSTANCE");
        field.setAccessible(true);
        field.set(null, logger);

        // Use logger
        Logger log = Logger.getInstance();
        log.info("App started");
        log.debug("Debug message");
        log.warn("Warning message");
        log.error("Error occurred", new IllegalStateException("Something went wrong"));

        // Graceful shutdown
        log.close();
    }
}
```

## 🔉 Logging Levels

| Level | Weight | Usage Example |
|-------|--------|---------------|
| `TRACE` | 0 | Detailed diagnostic output |
| `DEBUG` | 10 | Developer debugging info |
| `INFO` | 20 | Normal application flow |
| `WARN` | 30 | Unexpected but recoverable |
| `ERROR` | 40 | Critical failure or exception |

## 🧩 Configuration Options

### Builder Pattern (Recommended)

```java
Logger logger = new Logger.Builder()
    .name("BillingService")                    // Logger name
    .filter(Filters.levelAtLeast(LogLevel.INFO)) // Global filter
    .appenders(List.of(                        // Appenders list
        new ConsoleAppender(new PatternFormatter()),
        new RollingFileAppender(
            Path.of("logs"), 
            "billing", 
            50 * 1024 * 1024,  // Max file size: 50MB
            10                  // Max files to keep
        )
    ))
    .queueCapacity(20000)                      // Queue size
    .overflow(OverflowPolicy.BLOCK)            // Overflow policy
    .shutdownHook(true)                        // Install shutdown hook
    .timeProvider(TimeProvider.system())       // Time provider
    .build();
```

### Builder Methods

- `name(String)` - Set logger name
- `filter(LogFilter)` - Set global filter
- `appenders(List<LogAppender>)` - Set appenders
- `queueCapacity(int)` - Set queue capacity (default: 10,000)
- `overflow(OverflowPolicy)` - Set overflow policy (default: `DROP_OLDEST`)
- `shutdownHook(boolean)` - Install shutdown hook (default: `true`)
- `timeProvider(TimeProvider)` - Set time provider (default: system time)

## 🔍 Filters

### Built-in Filters

```java
// Level filter
Filters.levelAtLeast(LogLevel.INFO)

// Regex filter
Filters.messageMatches(".*error.*")

// Logical composition
Filters.and(
    Filters.levelAtLeast(LogLevel.WARN),
    Filters.not(Filters.messageMatches(".*secret.*"))
)

Filters.or(
    Filters.levelAtLeast(LogLevel.ERROR),
    Filters.messageMatches(".*critical.*")
)

// Accept all
Filters.ACCEPT_ALL
```

### Custom Filter

```java
public final class UserFilter implements LogFilter {
    @Override
    public boolean test(LogRecord r) {
        return r.getLevel().isEnabledAt(LogLevel.WARN);
    }
}
```

## 📝 Formatters

### Pattern Formatter

```java
PatternFormatter formatter = new PatternFormatter(
    "{ts} {lvl} [{thread}] {logger} - {msg}{ex}"
);
```

**Pattern tokens:**
- `{ts}` - Timestamp
- `{lvl}` - Log level
- `{thread}` - Thread name
- `{logger}` - Logger name
- `{msg}` - Message
- `{ex}` - Exception stack trace

### JSON Formatter

```java
JsonFormatter formatter = new JsonFormatter();
```

Outputs log records as JSON with all fields.

## 📤 Appenders

### Console Appender

```java
new ConsoleAppender(new PatternFormatter())
```

### File Appender

```java
new FileAppender(
    Path.of("logs/app.log"),  // File path
    new JsonFormatter(),       // Formatter
    500                        // Buffer size
)
```

### Rolling File Appender

```java
new RollingFileAppender(
    Path.of("logs"),           // Directory
    "app",                     // File prefix
    256 * 1024,                // Max file size (256KB)
    3,                         // Max files to keep
    new PatternFormatter()     // Formatter
)
```

### Custom Appender

```java
public final class KafkaAppender implements LogAppender {
    private final KafkaProducer<String, String> producer;
    
    public KafkaAppender(KafkaProducer<String, String> p) {
        this.producer = p;
    }

    @Override
    public void append(LogRecord r) {
        producer.send(new ProducerRecord<>("logs", r.getMessage()));
    }

    @Override
    public void close() {
        producer.close();
    }
}
```

## 🔒 Thread Safety and Queue Policies

- **Lock-free logging** - Logging calls are lock-free (enqueue-only)
- **Background worker** - Single worker thread handles formatting and writing sequentially
- **Overflow policies:**
  - `BLOCK` - Wait for queue space (may block calling thread)
  - `DROP_NEW` - Discard newest message when queue is full
  - `DROP_OLDEST` - Remove oldest message and enqueue new one (default)

### Recommended Production Setup

- Large queue (`queueCapacity = 64k-256k`)
- `DROP_OLDEST` for burst traffic
- `PatternFormatter` (faster than JSON)
- Single `RollingFileAppender`

## 🧹 Shutdown & Error Handling

- `Logger.close()` flushes the queue and closes all appenders
- JVM shutdown hook auto-closes the logger on exit (if enabled)
- Worker exceptions are logged to stderr and recovered automatically

## 💡 Example Output

```
2025-11-08T16:06:03.136Z INFO  [main] MyService - App started
2025-11-08T16:06:03.137Z DEBUG [pool-2-thread-1] MyService - Task 0
2025-11-08T16:06:03.138Z DEBUG [pool-2-thread-2] MyService - Task 1
...
2025-11-08T16:06:03.140Z ERROR [main] MyService - Error occurred
java.lang.IllegalStateException: Boom
    at com.example.logger.demo.DemoMain.main(DemoMain.java:46)
    ...
```

## 🧪 Testing

Run all tests:
```bash
mvn test
```

Test suite includes:
- **LoggerConcurrencyTest** - Thread-safety under heavy load
- **FiltersTest** - Correctness of filters and logical operations
- **RollingFileAppenderTest** - Log file rotation
- **JsonFormatterTest** - JSON formatting
- **IntegrationSmokeTest** - End-to-end logging flow

## ⚡ Performance Tips

1. **Increase queue capacity** to reduce drops under burst load
2. **Prefer PatternFormatter** (faster than JSON)
3. **Use single rolling file appender** per service
4. **Disable DEBUG and TRACE levels** in production
5. **Use DROP_OLDEST policy** for high-throughput scenarios

## 🧰 Troubleshooting

| Issue | Possible Cause | Fix |
|-------|---------------|-----|
| Logs missing | Queue overflow | Increase `queueCapacity` or change policy |
| Duplicated logs | Multiple Logger instances | Use `Logger.getInstance()` only |
| Logs lost on exit | Not calling `close()` | Call `log.close()` or rely on `ShutdownHook` |
| I/O errors | Disk full / permissions | Check log paths or use retry wrapper |

## 📜 License

MIT License — free for commercial and educational use.

## 🗺️ Roadmap

- [ ] Time-based rotation (hourly/daily)
- [ ] MDC/context support
- [ ] Async batching for HTTP/ELK
- [ ] JFR event appender

## 📚 API Reference

### Logger Methods

```java
// Get singleton instance
Logger logger = Logger.getInstance();

// Logging methods
logger.trace(String message);
logger.debug(String message);
logger.info(String message);
logger.warn(String message);
logger.error(String message);
logger.error(String message, Throwable error);

// Generic log method
logger.log(LogLevel level, String message);
logger.log(LogLevel level, String message, Throwable error);
logger.log(LogLevel level, String message, LogFilter extraFilter);
logger.log(LogLevel level, String message, Throwable error, LogFilter extraFilter);

// Shutdown
logger.close();
```

### LogRecord

```java
LogRecord record = new LogRecord.Builder()
    .level(LogLevel.INFO)
    .logger("MyService")
    .message("Hello World")
    .error(exception)
    .timestamp(Instant.now())
    .build();
```

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

