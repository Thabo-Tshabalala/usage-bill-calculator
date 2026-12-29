package com.usagebill.model;

public record UsageRecord(String type, String quantity) {
    public UsageRecord(String type, int quantity) {
        this(type, String.valueOf(quantity));
    }

    public UsageRecord {
        type = (type == null) ? "" : type.trim();
        quantity = (quantity == null) ? "" : quantity.trim();
    }
}
