package com.usagebill.io;

import com.usagebill.model.UsageRecord;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CsvUsageReader {

    public List<UsageRecord> read(Path filePath) throws IOException {
        Objects.requireNonNull(filePath, "filePath must not be null");
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            return read(reader);
        }
    }

    public List<UsageRecord> read(Reader reader) throws IOException {
        Objects.requireNonNull(reader, "reader must not be null");
        BufferedReader buffered = (reader instanceof BufferedReader br) ? br : new BufferedReader(reader);
        List<String> lines = new ArrayList<>();
        String line;
        while ((line = buffered.readLine()) != null) {
            lines.add(line);
        }
        return parseLines(lines);
    }

    public List<UsageRecord> parseLines(List<String> lines) {
        Objects.requireNonNull(lines, "lines must not be null");
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("CSV input is empty; expected header 'type,quantity'");
        }

        validateHeader(lines.get(0));

        List<UsageRecord> records = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String rawLine = lines.get(i);
            if (rawLine == null || rawLine.isBlank()) {
                continue;
            }
            records.add(parseRecordLine(rawLine, i + 1));
        }
        return List.copyOf(records);
    }

    private void validateHeader(String headerLine) {
        if (headerLine == null) {
            throw new IllegalArgumentException("CSV header must not be null");
        }
        String[] columns = headerLine.replace("\uFEFF", "").split(",", -1);
        if (columns.length != 2
                || !columns[0].trim().equalsIgnoreCase("type")
                || !columns[1].trim().equalsIgnoreCase("quantity")) {
            throw new IllegalArgumentException(
                    "Invalid CSV header: expected 'type,quantity' but found '" + headerLine.trim() + "'");
        }
    }

    private UsageRecord parseRecordLine(String line, int lineNumber) {
        String[] parts = line.split(",", -1);
        if (parts.length != 2) {
            throw new IllegalArgumentException(
                    "Malformed CSV row at line " + lineNumber + ": '" + line.trim() + "'");
        }

        String type = parts[0].trim();
        String quantityText = parts[1].trim();
        return new UsageRecord(type, quantityText);
    }
}
