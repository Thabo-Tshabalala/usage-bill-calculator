package com.usagebill.model;

import java.math.BigDecimal;

public record UsageRate(int includedUnits, BigDecimal ratePerExtraUnit) {
    public UsageRate {
        if (includedUnits < 0 || ratePerExtraUnit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Allowance and rate must not be negative");
        }
    }
}
