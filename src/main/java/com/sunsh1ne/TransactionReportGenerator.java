package com.sunsh1ne;

import com.sunsh1ne.model.Transaction;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class TransactionReportGenerator {
    private TransactionReportGenerator() {}

    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("MM-yyyy");
    private static final double BAR_UNIT = 1000.0;

    public static void printBalanceReport(double totalBalance) {
        System.out.println("Total Balance: " + totalBalance);
    }

    public static void printTransactionsCountReport(String monthYear, int count) {
        System.out.println("Number of transactions in " + monthYear + ": " + count);
    }

    public static void printTopExpensesReport(List<Transaction> transactions) {
        System.out.println("Top 10 Expenses:");
        transactions.forEach(t -> System.out.println(t.getDescription() + " - " + t.getAmount()));
    }

    public static void printExpensesByCategoryAndMonthReport(List<Transaction> transactions) {
        System.out.println("\n=== EXPENSES BY CATEGORY AND MONTH ===");

        Map<String, Map<String, Double>> expensesByCategoryMonth = transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .collect(Collectors.groupingBy(
                        Transaction::getDescription,
                        Collectors.groupingBy(
                                t -> parseDate(t.getDate()).format(MONTH_FORMATTER),
                                Collectors.summingDouble(Transaction::getAmount)
                        )
                ));

        expensesByCategoryMonth.forEach((category, monthMap) -> {
            System.out.println("\n" + category.toUpperCase() + ":");
            monthMap.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> {
                        String month = entry.getKey();
                        double amount = entry.getValue();
                        int barLength = (int) Math.abs(amount / BAR_UNIT);
                        String bar = "*".repeat(Math.max(0, barLength));
                        System.out.printf("  %s: %s %.2f (%s)%n", month, bar, amount, formatAmount(amount));
                    });
        });
    }

    private static java.time.LocalDate parseDate(String dateStr) {
        return java.time.LocalDate.parse(dateStr,
                java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy"));
    }

    private static String formatAmount(double amount) {
        return String.format("%,.2f", Math.abs(amount));
    }
}
