package com.shop.utilities;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Reads simple comma-separated data (no quoted commas); the header row is skipped. */
public final class CsvReader {
    private CsvReader() {}
    public static Object[][] read(String file) {
        try {
            return Files.readAllLines(Path.of("test-data", file)).stream().skip(1)
                    .filter(l -> !l.isBlank()).map(l -> (Object[]) l.split(",", -1)).toArray(Object[][]::new);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read test data " + file, e);
        }
    }
}
