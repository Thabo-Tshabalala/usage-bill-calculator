package com.usagebill;

import com.usagebill.billing.BillCalculator;
import com.usagebill.io.BillFormatter;
import com.usagebill.io.CsvUsageReader;
import com.usagebill.model.Bill;
import com.usagebill.model.BillingPlan;
import com.usagebill.model.UsageRecord;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

public class UsageBillApp {

    private static final String DEFAULT_RESOURCE = "/sample-usage.csv";

    public static void main(String[] args) {
        try {
            CsvUsageReader reader = new CsvUsageReader();
            List<UsageRecord> records = loadRecords(args, reader);

            BillCalculator calculator = new BillCalculator(BillingPlan.smartPlan());
            Bill bill = calculator.calculate(records);

            BillFormatter formatter = new BillFormatter();
            System.out.println(formatter.format(bill));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static List<UsageRecord> loadRecords(String[] args, CsvUsageReader reader) throws IOException {
        if (args.length > 0) {
            return reader.read(Path.of(args[0]));
        }

        InputStream stream = UsageBillApp.class.getResourceAsStream(DEFAULT_RESOURCE);
        if (stream == null) {
            throw new IllegalStateException("Bundled sample resource not found: " + DEFAULT_RESOURCE);
        }
        try (InputStreamReader inputReader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return reader.read(inputReader);
        }
    }
}
