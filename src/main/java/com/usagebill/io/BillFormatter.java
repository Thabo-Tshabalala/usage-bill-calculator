package com.usagebill.io;

import com.usagebill.model.Bill;
import com.usagebill.model.RejectedRecord;
import com.usagebill.model.UsageSummary;
import com.usagebill.model.UsageType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class BillFormatter {

    public String format(Bill bill) {
        Objects.requireNonNull(bill, "bill must not be null");

        List<String> lines = new ArrayList<>();
        lines.add(bill.planName() + ": monthly bill");
        lines.add("");
        lines.add(String.format(Locale.ROOT, "%-10s%11s%16s%12s", "Usage", "Used", "Charged for", "Amount"));

        for (UsageSummary summary : bill.usageSummaries()) {
            UsageType type = summary.usageType();
            lines.add(String.format(
                    Locale.ROOT,
                    "%-10s%11s%16s%12s",
                    type.displayName(),
                    formatUnits(type, summary.usedUnits()),
                    formatUnits(type, summary.chargedUnits()),
                    formatCurrency(summary.extraCharge())
            ));
        }

        lines.add("");
        lines.add(String.format(Locale.ROOT, "%-25s%24s", "Monthly fee", formatCurrency(bill.monthlyFee())));
        lines.add(String.format(Locale.ROOT, "%-25s%24s", "Extra usage", formatCurrency(bill.extraUsageTotal())));
        lines.add(String.format(Locale.ROOT, "%-25s%24s", "TOTAL", formatCurrency(bill.totalAmount())));

        if (!bill.rejectedRecords().isEmpty()) {
            lines.add("");
            lines.add("Rejected records");
            for (RejectedRecord rejected : bill.rejectedRecords()) {
                lines.add(String.format(
                        Locale.ROOT,
                        "  Record %d: %s,%s (%s)",
                        rejected.recordNumber(),
                        rejected.record().type(),
                        rejected.record().quantity(),
                        rejected.reason()
                ));
            }
        }

        return String.join("\n", lines);
    }

    private static String formatUnits(UsageType type, long units) {
        String unit = type.unitLabel();
        return unit.isEmpty() ? Long.toString(units) : units + " " + unit;
    }

    private static String formatCurrency(BigDecimal amount) {
        return "R" + amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
