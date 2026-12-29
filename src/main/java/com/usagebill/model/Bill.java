package com.usagebill.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public record Bill(
        String planName,
        List<UsageSummary> usageSummaries,
        BigDecimal monthlyFee,
        BigDecimal extraUsageTotal,
        BigDecimal totalAmount,
        List<RejectedRecord> rejectedRecords
) {
    public Bill {
        Objects.requireNonNull(planName, "planName must not be null");
        usageSummaries = List.copyOf(Objects.requireNonNull(usageSummaries, "usageSummaries must not be null"));
        Objects.requireNonNull(monthlyFee, "monthlyFee must not be null");
        Objects.requireNonNull(extraUsageTotal, "extraUsageTotal must not be null");
        Objects.requireNonNull(totalAmount, "totalAmount must not be null");
        rejectedRecords = List.copyOf(Objects.requireNonNull(rejectedRecords, "rejectedRecords must not be null"));
    }
}
