# Usage Bill Calculator

A console application that calculates a mobile customer's monthly bill from usage records on the Smart plan.

## Language Version and Commands

Built with **Java 21** and **Maven**.

Build the code and run the tests:
```bash
mvn test
```

Run the application:
```bash
mvn compile exec:java
```

To run with your own CSV file: Update the file in the resources folder

## Choices and Assumptions

- **Package structure (`model`, `billing`, `io`)**: Reading CSV input (`io`), calculating the bill (`billing`), and formatting the output (`io`) are kept in separate classes so calculation logic has no CSV or console code mixed into it.
- **Immutable `record` classes and `BillingPlan`**: Data objects (`UsageRecord`, `Bill`, `UsageSummary`, `RejectedRecord`, `BillingPlan`, `UsageRate`) use Java `record` classes so they cannot be accidentally modified. Plan prices and allowances live in `BillingPlan`, and unit conversion lives on the `UsageType` enum.
- **`BigDecimal` and `long`**: Money calculations use `BigDecimal` (rounded to 2 decimal places) instead of `double` to avoid floating-point rounding bugs, and total units use `long` so large files do not overflow.
- **Zero usage (`0`) and empty files**: A quantity of `0` (for example `VOICE,0` or `DATA,0`) is accepted as valid zero usage. A file with only the header still bills the fixed `R99.00` monthly fee with `0` usage.
- **Invalid numbers and check order**: Non-whole numbers (such as `DATA,abc` or `VOICE,12.5`) are rejected per record instead of stopping the whole bill. If a record has multiple issues (such as `FAX,-5`), usage type is checked first (`unknown usage type`).
- **CSV structure errors**: A missing header, unreadable file, or row with missing/extra commas stops with a clear error message rather than silently misreading columns.
- **Formatting and spaces**: Usage types are case-insensitive (`voice` matches `VOICE`), extra spaces and blank lines are ignored, and the `Rejected records` section is left out when every record is valid.

## How I Used AI

I used AI to help write and review code and tests, spot edge-case bugs, and suggest fixes. I read through and understood every class myself, ran the test suite across boundary cases, and checked that the sample data gives the expected `R114.85` total.

## What I Would Improve With More Time

- **Load plans from a config file**: Smart plan prices and allowances are hardcoded in `BillingPlan.smartPlan()`. Reading plans from a config file would let us change prices or add plans without recompiling the code.
- **Clearer reason for oversized numbers**: Give a specific rejection reason (instead of `quantity is not a whole number`) when a whole number exceeds `Integer.MAX_VALUE`.
- **Dynamic column spacing**: `BillFormatter` uses fixed column widths, which works well for normal bills, but sizing columns based on the longest value would keep the table aligned even if usage numbers get very large.
