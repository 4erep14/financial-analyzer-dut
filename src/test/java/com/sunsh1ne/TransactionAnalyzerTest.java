package com.sunsh1ne;

import com.sunsh1ne.model.Transaction;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static com.sunsh1ne.TransactionAnalyzer.*;

public class TransactionAnalyzerTest {
    private final List<Transaction> sampleTransactions = Arrays.asList(
            new Transaction("01-01-2025", 1000.0, "Income"),
            new Transaction("15-01-2025", -250.0, "Expense"),
            new Transaction("20-01-2025", -1500.0, "Expense"),
            new Transaction("05-02-2025", -800.0, "Expense"),
            new Transaction("12-02-2025", 500.0, "Income"),
            new Transaction("25-01-2025", -300.0, "Expense")
    );


    @Test
    public void testCalculateTotalBalance() {
        Double result = calculateTotalBalance(sampleTransactions);
        Assertions.assertEquals(-1350.0, result, 0.01);
    }

    @Test
    public void testCountTransactionsByMonth() {
        Assertions.assertEquals(4, countTransactionsByMonth(sampleTransactions, "01-2025"));
        Assertions.assertEquals(2, countTransactionsByMonth(sampleTransactions, "02-2025"));
        Assertions.assertEquals(0, countTransactionsByMonth(sampleTransactions, "03-2025"));
    }

    @Test
    public void testFindTopExpenses() {
        List<Transaction> topExpenses = findTopExpenses(sampleTransactions);
        Assertions.assertEquals(4, topExpenses.size());
        Assertions.assertEquals(-1500.0, topExpenses.get(0).getAmount());
    }

}
