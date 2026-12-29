package com.usagebill.billing;

import com.usagebill.model.Bill;
import com.usagebill.model.BillingPlan;
import com.usagebill.model.RejectedRecord;
import com.usagebill.model.UsageRate;
import com.usagebill.model.UsageRecord;
import com.usagebill.model.UsageSummary;
import com.usagebill.model.UsageType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BillCalculatorTest {

    private BillCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new BillCalculator(BillingPlan.smartPlan());
    }

    @Test
    void sampleDataProducesExpectedTotalsAndRejectedRecords() {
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

        assertEquals(new BigDecimal("99.00"), bill.monthlyFee());
        assertEquals(new BigDecimal("15.85"), bill.extraUsageTotal());
        assertEquals(new BigDecimal("114.85"), bill.totalAmount());

        UsageSummary voice = summaryFor(bill, UsageType.VOICE);
        assertEquals(35L, voice.usedUnits());
        assertEquals(5L, voice.chargedUnits());
        assertEquals(new BigDecimal("7.50"), voice.extraCharge());

        UsageSummary data = summaryFor(bill, UsageType.DATA);
        assertEquals(570L, data.usedUnits());
        assertEquals(70L, data.chargedUnits());
        assertEquals(new BigDecimal("7.00"), data.extraCharge());

        UsageSummary sms = summaryFor(bill, UsageType.SMS);
        assertEquals(3L, sms.usedUnits());
        assertEquals(3L, sms.chargedUnits());
        assertEquals(new BigDecimal("1.35"), sms.extraCharge());

        assertEquals(
                List.of(
                        new RejectedRecord(8, new UsageRecord("FAX", 1), "unknown usage type"),
                        new RejectedRecord(9, new UsageRecord("DATA", -50), "negative quantity")
                ),
                bill.rejectedRecords()
        );
    }

    @ParameterizedTest
    @CsvSource({
            "0, 0",
            "1, 1",
            "59, 1",
            "60, 1",
            "61, 2",
            "120, 2",
            "125, 3"
    })
    void voiceCallSecondsRoundUpToNextFullMinute(int seconds, long expectedMinutes) {
        Bill bill = calculator.calculate(List.of(new UsageRecord("VOICE", seconds)));

        UsageSummary voice = summaryFor(bill, UsageType.VOICE);
        assertEquals(expectedMinutes, voice.usedUnits());
    }

    @Test
    void eachVoiceCallIsRoundedIndividuallyNotAfterSummingSeconds() {
        Bill bill = calculator.calculate(List.of(
                new UsageRecord("VOICE", 30),
                new UsageRecord("VOICE", 30)
        ));

        UsageSummary voice = summaryFor(bill, UsageType.VOICE);
        assertEquals(2L, voice.usedUnits());
    }

    @Test
    void usageExactlyAtIncludedLimitIncursNoExtraCharge() {
        Bill bill = calculator.calculate(List.of(
                new UsageRecord("VOICE", 1800),
                new UsageRecord("DATA", 500)
        ));

        assertEquals(new BigDecimal("0.00"), bill.extraUsageTotal());
        assertEquals(new BigDecimal("99.00"), bill.totalAmount());
        assertEquals(0L, summaryFor(bill, UsageType.VOICE).chargedUnits());
        assertEquals(0L, summaryFor(bill, UsageType.DATA).chargedUnits());
    }

    @Test
    void singleUnitAboveIncludedAllowanceIsCharged() {
        Bill bill = calculator.calculate(List.of(
                new UsageRecord("VOICE", 1800),
                new UsageRecord("VOICE", 1),
                new UsageRecord("DATA", 501)
        ));

        UsageSummary voice = summaryFor(bill, UsageType.VOICE);
        assertEquals(31L, voice.usedUnits());
        assertEquals(1L, voice.chargedUnits());
        assertEquals(new BigDecimal("1.50"), voice.extraCharge());

        UsageSummary data = summaryFor(bill, UsageType.DATA);
        assertEquals(501L, data.usedUnits());
        assertEquals(1L, data.chargedUnits());
        assertEquals(new BigDecimal("0.10"), data.extraCharge());
    }

    @Test
    void recordCrossingIncludedLimitChargesOnlyRemainder() {
        Bill bill = calculator.calculate(List.of(
                new UsageRecord("VOICE", 28 * 60),
                new UsageRecord("VOICE", 6 * 60)
        ));

        UsageSummary voice = summaryFor(bill, UsageType.VOICE);
        assertEquals(34L, voice.usedUnits());
        assertEquals(4L, voice.chargedUnits());
        assertEquals(new BigDecimal("6.00"), voice.extraCharge());
        assertEquals(new BigDecimal("105.00"), bill.totalAmount());
    }

    @Test
    void rejectedRecordsIncludingNonWholeQuantitiesDoNotStopProcessing() {
        Bill bill = calculator.calculate(List.of(
                new UsageRecord("PAGER", 10),
                new UsageRecord("VOICE", -120),
                new UsageRecord("FAX", -5),
                new UsageRecord("DATA", "abc"),
                new UsageRecord("VOICE", "12.5"),
                new UsageRecord("VOICE", 1800),
                new UsageRecord("SMS", 1)
        ));

        assertEquals(5, bill.rejectedRecords().size());
        assertEquals("unknown usage type", bill.rejectedRecords().get(0).reason());
        assertEquals(1, bill.rejectedRecords().get(0).recordNumber());
        assertEquals("negative quantity", bill.rejectedRecords().get(1).reason());
        assertEquals(2, bill.rejectedRecords().get(1).recordNumber());
        assertEquals("unknown usage type", bill.rejectedRecords().get(2).reason());
        assertEquals(3, bill.rejectedRecords().get(2).recordNumber());
        assertEquals("quantity is not a whole number", bill.rejectedRecords().get(3).reason());
        assertEquals(4, bill.rejectedRecords().get(3).recordNumber());
        assertEquals("quantity is not a whole number", bill.rejectedRecords().get(4).reason());
        assertEquals(5, bill.rejectedRecords().get(4).recordNumber());

        assertEquals(30L, summaryFor(bill, UsageType.VOICE).usedUnits());
        assertEquals(0L, summaryFor(bill, UsageType.VOICE).chargedUnits());
        assertEquals(new BigDecimal("0.45"), summaryFor(bill, UsageType.SMS).extraCharge());
        assertEquals(new BigDecimal("99.45"), bill.totalAmount());
    }

    @Test
    void largeTotalsExceedingIntMaxValueDoNotOverflow() {
        Bill bill = calculator.calculate(List.of(
                new UsageRecord("DATA", 2_000_000_000),
                new UsageRecord("DATA", 2_000_000_000)
        ));

        UsageSummary data = summaryFor(bill, UsageType.DATA);
        assertEquals(4_000_000_000L, data.usedUnits());
        assertEquals(3_999_999_500L, data.chargedUnits());
    }

    @Test
    void emptyAndZeroUsageProduceBaseMonthlyFeeOnly() {
        Bill emptyBill = calculator.calculate(List.of());
        assertEquals(new BigDecimal("99.00"), emptyBill.totalAmount());
        assertTrue(emptyBill.rejectedRecords().isEmpty());

        Bill zeroBill = calculator.calculate(List.of(
                new UsageRecord("VOICE", 0),
                new UsageRecord("DATA", 0),
                new UsageRecord("SMS", 0)
        ));
        assertEquals(new BigDecimal("99.00"), zeroBill.totalAmount());
        assertTrue(zeroBill.rejectedRecords().isEmpty());
    }

    @Test
    void usageTypeMatchingIsCaseInsensitiveAndTrimsWhitespace() {
        Bill bill = calculator.calculate(List.of(
                new UsageRecord(" voice ", 60),
                new UsageRecord("Data", 10),
                new UsageRecord("sms", 2)
        ));

        assertTrue(bill.rejectedRecords().isEmpty());
        assertEquals(1L, summaryFor(bill, UsageType.VOICE).usedUnits());
        assertEquals(10L, summaryFor(bill, UsageType.DATA).usedUnits());
        assertEquals(2L, summaryFor(bill, UsageType.SMS).usedUnits());
    }

    @Test
    void calculatorIsStatelessAcrossMultipleRuns() {
        List<UsageRecord> records = List.of(new UsageRecord("VOICE", 1800));

        Bill firstRun = calculator.calculate(records);
        Bill secondRun = calculator.calculate(records);

        assertEquals(new BigDecimal("99.00"), firstRun.totalAmount());
        assertEquals(new BigDecimal("99.00"), secondRun.totalAmount());
    }

    @Test
    void calculatorSupportsAlternativePlanConfiguration() {
        BillingPlan customPlan = new BillingPlan(
                "Lite plan",
                new BigDecimal("49.00"),
                Map.of(
                        UsageType.VOICE, new UsageRate(10, new BigDecimal("2.00")),
                        UsageType.DATA, new UsageRate(100, new BigDecimal("0.20")),
                        UsageType.SMS, new UsageRate(5, new BigDecimal("0.50"))
                )
        );
        BillCalculator customCalculator = new BillCalculator(customPlan);

        Bill bill = customCalculator.calculate(List.of(
                new UsageRecord("VOICE", 720), // 12 min -> 2 extra @ R2.00 = R4.00
                new UsageRecord("SMS", 7)      // 7 SMS -> 2 extra @ R0.50 = R1.00
        ));

        assertEquals("Lite plan", bill.planName());
        assertEquals(new BigDecimal("5.00"), bill.extraUsageTotal());
        assertEquals(new BigDecimal("54.00"), bill.totalAmount());
    }

    private static UsageSummary summaryFor(Bill bill, UsageType type) {
        return bill.usageSummaries().stream()
                .filter(s -> s.usageType() == type)
                .findFirst()
                .orElseThrow();
    }
}
