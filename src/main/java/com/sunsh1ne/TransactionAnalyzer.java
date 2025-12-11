package com.sunsh1ne;

import com.sunsh1ne.model.Transaction;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

public abstract class TransactionAnalyzer {
    private TransactionAnalyzer() {}

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public static Double calculateTotalBalance(List<Transaction> transactions) {
        return transactions.stream()
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public static Integer countTransactionsByMonth(List<Transaction> transactions, String monthYear) {
        return (int) transactions.stream()
                .map(transaction -> LocalDate.parse(transaction.getDate(), DATE_FORMATTER)
                .format(DateTimeFormatter.ofPattern("MM-yyyy")))
                .filter(transactionMonthYear -> transactionMonthYear.equals(monthYear))
                .count();
    }

    public static List<Transaction> findTopExpenses(List<Transaction> transactions) {
        return transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .sorted(Comparator.comparing(Transaction::getAmount))
                .limit(10)
                .toList();
    }

    public static Transaction findMaxExpense(List<Transaction> transactions, String startDate, String endDate) {
        LocalDate start = parseDate(startDate);
        LocalDate end = parseDate(endDate);

        return transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .filter(t -> {
                    LocalDate txDate = parseDate(t.getDate());
                    return !txDate.isBefore(start) && !txDate.isAfter(end);
                })
                .max(Comparator.comparing(Transaction::getAmount))
                .orElse(null);
    }

    public static Transaction findMinExpense(List<Transaction> transactions, String monthYear) {
        return transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .filter(t -> {
                    String txMonthYear = parseDate(t.getDate()).format(DateTimeFormatter.ofPattern("MM-yyyy"));
                    return txMonthYear.equals(monthYear);
                })
                .min(Comparator.comparing(Transaction::getAmount))
                .orElse(null);
    }

    private static LocalDate parseDate(String dateStr) {
        return LocalDate.parse(dateStr, DATE_FORMATTER);
    }
}