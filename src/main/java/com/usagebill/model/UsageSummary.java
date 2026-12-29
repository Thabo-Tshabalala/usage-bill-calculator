package com.usagebill.model;

import java.math.BigDecimal;
import java.util.Objects;

public record UsageSummary(
        UsageType usageType,
        long usedUnits,
        long chargedUnits,
        BigDecimal extraCharge
) {
    public UsageSummary {
        Objects.requireNonNull(usageType, "usageType must not be null");
        Objects.requireNonNull(extraCharge, "extraCharge must not be null");
    }
}
