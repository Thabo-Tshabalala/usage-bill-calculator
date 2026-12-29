package com.usagebill.model;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public record BillingPlan(String name, BigDecimal monthlyFee, Map<UsageType, UsageRate> rates) {
    public BillingPlan {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Plan name must not be blank");
        }
        if (monthlyFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Monthly fee must not be negative");
        }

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
