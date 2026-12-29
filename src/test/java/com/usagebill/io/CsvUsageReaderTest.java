package com.usagebill.io;

import com.usagebill.model.UsageRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvUsageReaderTest {

    private final CsvUsageReader reader = new CsvUsageReader();

    @Test
    void readsBundledSampleCsvFile() throws IOException {
        InputStream stream = getClass().getResourceAsStream("/sample-usage.csv");
        assertNotNull(stream);

        try (InputStreamReader inputReader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            List<UsageRecord> records = reader.read(inputReader);
            assertEquals(12, records.size());
            assertEquals(new UsageRecord("VOICE", 125), records.get(0));
            assertEquals(new UsageRecord("FAX", 1), records.get(7));
            assertEquals(new UsageRecord("DATA", -50), records.get(8));
            assertEquals(new UsageRecord("DATA", 20), records.get(11));
        }
    }

    @Test
    void readsFromPathAndSkipsBlankLines(@TempDir Path tempDir) throws IOException {
        Path csvFile = tempDir.resolve("usage.csv");
        Files.writeString(csvFile, """
            type,quantity
            VOICE, 60

            SMS, 3
            """, StandardCharsets.UTF_8);

        List<UsageRecord> records = reader.read(csvFile);

        assertEquals(List.of(
                new UsageRecord("VOICE", 60),
                new UsageRecord("SMS", 3)
        ), records);
    }

    @Test
    void acceptsUtf8BomBeforeHeaderAndPreservesRawQuantityText() {
        List<UsageRecord> records = reader.parseLines(List.of("\uFEFFtype,quantity", "DATA,abc"));
        assertEquals(List.of(new UsageRecord("DATA", "abc")), records);
    }

    @Test
    void headerOnlyCsvReturnsEmptyList() {
        List<UsageRecord> records = reader.parseLines(List.of("type,quantity"));
        assertTrue(records.isEmpty());
    }

    @Test
    void rejectsMissingHeader() {
        assertThrows(IllegalArgumentException.class, () ->
                reader.parseLines(List.of("VOICE,125"))
        );
    }

    @Test
    void keepsMalformedRowsSoTheyCanBeRejected() {
        List<UsageRecord> records = reader.parseLines(List.of("type,quantity", "FAX", "VOICE,1,2"));

        assertEquals(List.of(
                new UsageRecord("FAX", ""),
                new UsageRecord("VOICE", "1,2")
        ), records);
    }
}
