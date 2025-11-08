package com.example.logger.util;

import java.io.PrintWriter;
import java.io.StringWriter;

public final class StackTraceUtils {
    private StackTraceUtils(){}
    public static String toString(Throwable t) {
        StringWriter sw = new StringWriter();
        t.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }
}
