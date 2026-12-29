package com.usagebill.model;

public record RejectedRecord(int recordNumber, UsageRecord record, String reason) {}
