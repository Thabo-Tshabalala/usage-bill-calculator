package com.usagebill.io;

import com.usagebill.billing.BillCalculator;
import com.usagebill.model.Bill;
import com.usagebill.model.BillingPlan;
import com.usagebill.model.UsageRecord;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class BillFormatterTest {

    private final BillFormatter formatter = new BillFormatter();
    private final BillCalculator calculator = new BillCalculator(BillingPlan.smartPlan());

    @Test
    void formatsSampleBillMatchingSpecification() {
        List<UsageRecord> sampleRecords = List.of(
                new UsageRecord("VOICE", 125),
                new UsageRecord("SMS", 2),
                new UsageRecord("DATA", 350),
                new UsageRecord("VOICE", 60),
                new UsageRecord("VOICE", 1500),
                new UsageRecord("VOICE", 185),
                new UsageRecord("DATA", 200),
                new UsageRecord("FAX", 1),
                new UsageRecord("DATA", -50),
                new UsageRecord("SMS", 1),
                new UsageRecord("VOICE", 61),
                new UsageRecord("DATA", 20)
        );

        Bill bill = calculator.calculate(sampleRecords);
        String formatted = formatter.format(bill);

        String expected = """
            Smart plan: monthly bill

            Usage            Used     Charged for      Amount
            Voice          35 min           5 min       R7.50
            Data           570 MB           70 MB       R7.00
            SMS                 3               3       R1.35

            Monthly fee                                R99.00
            Extra usage                                R15.85
            TOTAL                                     R114.85

            Rejected records
              Record 8: FAX,1 (unknown usage type)
              Record 9: DATA,-50 (negative quantity)""";

        assertEquals(expected, formatted);
    }

    @Test
    void omitsRejectedSectionWhenAllRecordsAreValid() {
        Bill bill = calculator.calculate(List.of(new UsageRecord("SMS", 1)));
        String formatted = formatter.format(bill);

        assertFalse(formatted.contains("Rejected records"));
    }
}
