package com.example.logger.api;

import java.util.function.Predicate;

@FunctionalInterface
public interface LogFilter extends Predicate<LogRecord> { }
