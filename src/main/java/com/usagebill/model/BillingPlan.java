package com.usagebill.model;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public record BillingPlan(String name, BigDecimal monthlyFee, Map<UsageType, UsageRate> rates) {
    public BillingPlan {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Plan name must not be blank");
        }
        Objects.requireNonNull(monthlyFee, "monthlyFee must not be null");
        if (monthlyFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("monthlyFee must not be negative");
        }
        Objects.requireNonNull(rates, "rates must not be null");

        EnumMap<UsageType, UsageRate> copy = new EnumMap<>(UsageType.class);
        copy.putAll(rates);
        for (UsageType type : UsageType.values()) {
            if (!copy.containsKey(type)) {
                throw new IllegalArgumentException("Missing rate configuration for usage type: " + type);
            }
        }
        rates = Collections.unmodifiableMap(copy);
    }

    public UsageRate rateFor(UsageType usageType) {
        Objects.requireNonNull(usageType, "usageType must not be null");
        return rates.get(usageType);
    }

    public static BillingPlan smartPlan() {
        Map<UsageType, UsageRate> rates = Map.of(
                UsageType.VOICE, new UsageRate(30, new BigDecimal("1.50")),
                UsageType.DATA, new UsageRate(500, new BigDecimal("0.10")),
                UsageType.SMS, new UsageRate(0, new BigDecimal("0.45"))
        );
        return new BillingPlan("Smart plan", new BigDecimal("99.00"), rates);
    }
}
