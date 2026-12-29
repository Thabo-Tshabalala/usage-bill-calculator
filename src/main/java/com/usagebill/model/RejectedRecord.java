package com.usagebill.model;

import java.util.Objects;

public record RejectedRecord(int recordNumber, UsageRecord record, String reason) {
    public RejectedRecord {
        if (recordNumber < 1) {
            throw new IllegalArgumentException("recordNumber must be positive");
        }
        Objects.requireNonNull(record, "record must not be null");
        Objects.requireNonNull(reason, "reason must not be null");
    }
}
