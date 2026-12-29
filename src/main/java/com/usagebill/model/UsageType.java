package com.usagebill.model;

import java.util.Locale;
import java.util.Optional;

public enum UsageType {
    VOICE("Voice", "min"),
    DATA("Data", "MB"),
    SMS("SMS", "");

    private final String displayName;
    private final String unitLabel;

    UsageType(String displayName, String unitLabel) {
        this.displayName = displayName;
        this.unitLabel = unitLabel;
    }

    public String displayName() {
        return displayName;
    }

    public String unitLabel() {
        return unitLabel;
    }

    public int toBillingUnits(int rawQuantity) {
        if (rawQuantity < 0) {
            throw new IllegalArgumentException("rawQuantity must not be negative: " + rawQuantity);
        }
        return switch (this) {
            case VOICE -> Math.ceilDiv(rawQuantity, 60);
            case DATA, SMS -> rawQuantity;
        };
    }

    public static Optional<UsageType> fromString(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        for (UsageType type : values()) {
            if (type.name().equals(normalized)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }
}
