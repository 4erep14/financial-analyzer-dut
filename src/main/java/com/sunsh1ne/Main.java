package com.sunsh1ne;

import com.sunsh1ne.model.Transaction;

import java.util.List;

import static com.sunsh1ne.TransactionAnalyzer.*;
import static com.sunsh1ne.TransactionCSVReader.loadFromUrl;
import static com.sunsh1ne.TransactionReportGenerator.*;

public class Main {
    public static void main(String[] args) {
        String filePath = "https://informer.com.ua/dut/java/pr2.csv";
        List<Transaction> transactions = loadFromUrl(filePath);


        Double totalBalance = calculateTotalBalance(transactions);
        printBalanceReport(totalBalance);

        String monthYear = "01-2024";
        int transactionsCount = countTransactionsByMonth(transactions, monthYear);
        printTransactionsCountReport(monthYear, transactionsCount);

        List<Transaction> topExpenses = findTopExpenses(transactions);
        printTopExpensesReport(topExpenses);

        printExpensesByCategoryAndMonthReport(transactions);
    }

}
