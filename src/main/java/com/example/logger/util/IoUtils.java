package com.example.logger.util;

import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;
import java.util.stream.Stream;

public final class IoUtils {
    private IoUtils(){}

    public static void ensureDir(Path dir) throws IOException {
        if (dir != null && !Files.exists(dir)) Files.createDirectories(dir);
    }

    public static void cleanupOldFiles(Path dir, String baseName, int retain) throws IOException {
        if (dir == null || retain <= 0) return;
        try (Stream<Path> s = Files.list(dir)) {
            var files = s.filter(p -> p.getFileName().toString().startsWith(baseName + "-") &&
                            p.getFileName().toString().endsWith(".log"))
                    .sorted(Comparator.reverseOrder())
                    .toList();
            for (int i = retain; i < files.size(); i++) {
                try { Files.deleteIfExists(files.get(i)); } catch (Exception ignored) {}
            }
        }
    }
}
