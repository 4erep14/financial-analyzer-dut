package com.sunsh1ne;

import com.sunsh1ne.model.Transaction;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Provides statistical analysis on a list of transactions:
 * monthly income/expense summaries, averages, and category breakdowns.
 */
public class TransactionStatisticsService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final List<Transaction> transactions;

    public TransactionStatisticsService(List<Transaction> transactions) {
        if (transactions == null) {
            throw new IllegalArgumentException("Transactions list must not be null");
        }
        this.transactions = Collections.unmodifiableList(transactions);
    }

    /**
     * Returns the total income (sum of all positive transactions).
     */
    public double getTotalIncome() {
        return transactions.stream()
                .filter(t -> t.getAmount() > 0)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    /**
     * Returns the total expenses (sum of all negative transactions, as a positive value).
     */
    public double getTotalExpenses() {
        return transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .mapToDouble(t -> Math.abs(t.getAmount()))
                .sum();
    }

    /**
     * Returns the average transaction amount across all transactions.
     */
    public double getAverageTransactionAmount() {
        return transactions.stream()
                .mapToDouble(Transaction::getAmount)
                .average()
                .orElse(0.0);
    }

    /**
     * Returns the average monthly expense (absolute value) across all months present in the data.
     */
    public double getAverageMonthlyExpense() {
        Map<String, Double> monthly = getMonthlyExpenseSummary();
        return monthly.values().stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }

    /**
     * Returns a map of "MM-yyyy" -> total expenses (as positive values) for each month.
     */
    public Map<String, Double> getMonthlyExpenseSummary() {
        return transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .collect(Collectors.groupingBy(
                        t -> parseDate(t.getDate()).format(DateTimeFormatter.ofPattern("MM-yyyy")),
                        TreeMap::new,
                        Collectors.summingDouble(t -> Math.abs(t.getAmount()))
                ));
    }

    /**
     * Returns a map of "MM-yyyy" -> total income for each month.
     */
    public Map<String, Double> getMonthlyIncomeSummary() {
        return transactions.stream()
                .filter(t -> t.getAmount() > 0)
                .collect(Collectors.groupingBy(
                        t -> parseDate(t.getDate()).format(DateTimeFormatter.ofPattern("MM-yyyy")),
                        TreeMap::new,
                        Collectors.summingDouble(Transaction::getAmount)
                ));
    }

    /**
     * Returns a map of "MM-yyyy" -> net balance (income - expenses) for each month.
     */
    public Map<String, Double> getMonthlyNetBalance() {
        Map<String, Double> income = getMonthlyIncomeSummary();
        Map<String, Double> expenses = getMonthlyExpenseSummary();

        Set<String> allMonths = new TreeSet<>();
        allMonths.addAll(income.keySet());
        allMonths.addAll(expenses.keySet());

        Map<String, Double> result = new TreeMap<>();
        for (String month : allMonths) {
            double net = income.getOrDefault(month, 0.0) - expenses.getOrDefault(month, 0.0);
            result.put(month, net);
        }
        return result;
    }

    /**
     * Returns the month with the highest expenses in "MM-yyyy" format,
     * or an empty Optional if there are no expense transactions.
     */
    public Optional<String> getMonthWithHighestExpenses() {
        return getMonthlyExpenseSummary().entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }

    /**
     * Returns the month with the highest income in "MM-yyyy" format,
     * or an empty Optional if there are no income transactions.
     */
    public Optional<String> getMonthWithHighestIncome() {
        return getMonthlyIncomeSummary().entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }

    /**
     * Returns the ratio of total expenses to total income (0.0 if income is zero).
     * A value greater than 1.0 means expenses exceeded income overall.
     */
    public double getExpenseToIncomeRatio() {
        double income = getTotalIncome();
        return income == 0.0 ? 0.0 : getTotalExpenses() / income;
    }

    /**
     * Returns a summary string with key financial statistics.
     */
    public String getSummary() {
        return String.format(
                "=== Financial Statistics Summary ===%n" +
                "Total Income:          %.2f%n" +
                "Total Expenses:        %.2f%n" +
                "Net Balance:           %.2f%n" +
                "Avg Transaction:       %.2f%n" +
                "Avg Monthly Expense:   %.2f%n" +
                "Expense/Income Ratio:  %.2f%n" +
                "Peak Expense Month:    %s%n" +
                "Peak Income Month:     %s",
                getTotalIncome(),
                getTotalExpenses(),
                getTotalIncome() - getTotalExpenses(),
                getAverageTransactionAmount(),
                getAverageMonthlyExpense(),
                getExpenseToIncomeRatio(),
                getMonthWithHighestExpenses().orElse("N/A"),
                getMonthWithHighestIncome().orElse("N/A")
        );
    }

    private LocalDate parseDate(String dateStr) {
        return LocalDate.parse(dateStr, DATE_FORMATTER);
    }
}
