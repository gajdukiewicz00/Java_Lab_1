package com.example.logger.formatters;

import com.example.logger.api.LogFormatter;
import com.example.logger.api.LogRecord;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.Map;

public final class JsonFormatter implements LogFormatter {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public String format(LogRecord r) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("ts", r.getTimestamp().toString());
        m.put("level", r.getLevel().name());
        m.put("thread", r.getThreadName());
        m.put("logger", r.getLoggerName());
        m.put("message", r.getMessage());
        if (!r.getMdc().isEmpty()) m.put("mdc", r.getMdc());
        if (r.getError() != null) m.put("error", r.getError().toString());
        try { return mapper.writeValueAsString(m); }
        catch (JsonProcessingException e) { return m.toString(); }
    }
}
