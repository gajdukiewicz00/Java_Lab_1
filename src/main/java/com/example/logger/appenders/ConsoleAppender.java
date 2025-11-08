package com.example.logger.appenders;

import com.example.logger.api.LogAppender;
import com.example.logger.api.LogFormatter;
import com.example.logger.api.LogRecord;
import com.example.logger.formatters.PatternFormatter;
import com.example.logger.util.StackTraceUtils;

public final class ConsoleAppender implements LogAppender {
    private final LogFormatter formatter;

    public ConsoleAppender() { this(new PatternFormatter()); }
    public ConsoleAppender(LogFormatter formatter){ this.formatter = formatter; }

    @Override
    public void append(LogRecord r) {
        String out = formatter.format(r);
        if (r.getError() != null) {
            out = out + System.lineSeparator() + StackTraceUtils.toString(r.getError());
        }
        // Один println — атомарность вывода строки
        System.out.println(out);
    }
}
