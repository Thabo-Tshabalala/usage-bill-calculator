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

public class CsvUsageReader {

    public List<UsageRecord> read(Path filePath) throws IOException {
        return parseLines(Files.readAllLines(filePath, StandardCharsets.UTF_8));
    }

    public List<UsageRecord> read(Reader reader) {
        return parseLines(new BufferedReader(reader).lines().toList());
    }

    public List<UsageRecord> parseLines(List<String> lines) {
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
            records.add(parseRecordLine(rawLine));
        }
        return List.copyOf(records);
    }

    private void validateHeader(String headerLine) {
        String[] columns = headerLine.replace("\uFEFF", "").split(",", -1);
        if (columns.length != 2
                || !columns[0].trim().equalsIgnoreCase("type")
                || !columns[1].trim().equalsIgnoreCase("quantity")) {
            throw new IllegalArgumentException(
                    "Invalid CSV header: expected 'type,quantity' but found '" + headerLine.trim() + "'");
        }
    }

    private UsageRecord parseRecordLine(String line) {
        String[] parts = line.split(",", 2);
        return new UsageRecord(parts[0], parts.length == 2 ? parts[1] : "");
    }
}
