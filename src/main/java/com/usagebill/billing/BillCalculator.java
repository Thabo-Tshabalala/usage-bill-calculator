package com.usagebill.billing;

import com.usagebill.model.Bill;
import com.usagebill.model.BillingPlan;
import com.usagebill.model.RejectedRecord;
import com.usagebill.model.UsageRate;
import com.usagebill.model.UsageRecord;
import com.usagebill.model.UsageSummary;
import com.usagebill.model.UsageType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class BillCalculator {

    private static final String UNKNOWN_USAGE_TYPE_REASON = "unknown usage type";
    private static final String INVALID_QUANTITY_REASON = "quantity is not a whole number";
    private static final String NEGATIVE_QUANTITY_REASON = "negative quantity";

    private final BillingPlan plan;

    public BillCalculator(BillingPlan plan) {
        this.plan = Objects.requireNonNull(plan, "plan must not be null");
    }

    public Bill calculate(List<UsageRecord> records) {
        Objects.requireNonNull(records, "records must not be null");

        Map<UsageType, UsageAccumulator> accumulators = initializeAccumulators();
        List<RejectedRecord> rejectedRecords = new ArrayList<>();

        for (int i = 0; i < records.size(); i++) {
            int recordNumber = i + 1;
            UsageRecord record = Objects.requireNonNull(records.get(i), "record must not be null");

            Optional<UsageType> maybeType = UsageType.fromString(record.type());
            if (maybeType.isEmpty()) {
                rejectedRecords.add(new RejectedRecord(recordNumber, record, UNKNOWN_USAGE_TYPE_REASON));
                continue;
            }

            int quantity;
            try {
                quantity = Integer.parseInt(record.quantity());
            } catch (NumberFormatException e) {
                rejectedRecords.add(new RejectedRecord(recordNumber, record, INVALID_QUANTITY_REASON));
                continue;
            }

            if (quantity < 0) {
                rejectedRecords.add(new RejectedRecord(recordNumber, record, NEGATIVE_QUANTITY_REASON));
                continue;
            }

            UsageType usageType = maybeType.get();
            int billingUnits = usageType.toBillingUnits(quantity);
            accumulators.get(usageType).addUsage(billingUnits);
        }

        List<UsageSummary> summaries = new ArrayList<>();
        BigDecimal extraUsageTotal = money(BigDecimal.ZERO);

        for (UsageType usageType : UsageType.values()) {
            UsageSummary summary = accumulators.get(usageType).toSummary(usageType);
            summaries.add(summary);
            extraUsageTotal = extraUsageTotal.add(summary.extraCharge());
        }

        BigDecimal monthlyFee = money(plan.monthlyFee());
        BigDecimal totalAmount = monthlyFee.add(extraUsageTotal);

        return new Bill(
                plan.name(),
                summaries,
                monthlyFee,
                extraUsageTotal,
                totalAmount,
                rejectedRecords
        );
    }

    private Map<UsageType, UsageAccumulator> initializeAccumulators() {
        Map<UsageType, UsageAccumulator> accumulators = new EnumMap<>(UsageType.class);
        for (UsageType usageType : UsageType.values()) {
            accumulators.put(usageType, new UsageAccumulator(plan.rateFor(usageType)));
        }
        return accumulators;
    }

    private static BigDecimal money(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private static final class UsageAccumulator {
        private final BigDecimal ratePerExtraUnit;
        private int remainingIncludedUnits;
        private long usedUnits;
        private long chargedUnits;

        private UsageAccumulator(UsageRate rate) {
            this.remainingIncludedUnits = rate.includedUnits();
            this.ratePerExtraUnit = rate.ratePerExtraUnit();
        }

        private void addUsage(int units) {
            int includedUsed = Math.min(units, remainingIncludedUnits);
            int extraUnits = units - includedUsed;

            remainingIncludedUnits -= includedUsed;
            usedUnits += units;
            chargedUnits += extraUnits;
        }

        private UsageSummary toSummary(UsageType usageType) {
            BigDecimal extraCharge = money(ratePerExtraUnit.multiply(BigDecimal.valueOf(chargedUnits)));
            return new UsageSummary(usageType, usedUnits, chargedUnits, extraCharge);
        }
    }
}
