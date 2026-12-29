package com.usagebill.model;

import java.math.BigDecimal;
import java.util.List;

public record Bill(
        String planName,
        List<UsageSummary> usageSummaries,
        BigDecimal monthlyFee,
        BigDecimal extraUsageTotal,
        BigDecimal totalAmount,
        List<RejectedRecord> rejectedRecords
) {
    public Bill {
        usageSummaries = List.copyOf(usageSummaries);
        rejectedRecords = List.copyOf(rejectedRecords);
    }
}
