package com.usagebill.model;

import java.math.BigDecimal;
import java.util.Objects;

public record UsageRate(int includedUnits, BigDecimal ratePerExtraUnit) {
    public UsageRate {
        if (includedUnits < 0) {
            throw new IllegalArgumentException("includedUnits must not be negative");
        }
        Objects.requireNonNull(ratePerExtraUnit, "ratePerExtraUnit must not be null");
        if (ratePerExtraUnit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("ratePerExtraUnit must not be negative");
        }
    }
}
