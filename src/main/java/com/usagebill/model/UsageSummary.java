package com.usagebill.model;

import java.math.BigDecimal;

public record UsageSummary(
        UsageType usageType,
        long usedUnits,
        long chargedUnits,
        BigDecimal extraCharge
) {}
