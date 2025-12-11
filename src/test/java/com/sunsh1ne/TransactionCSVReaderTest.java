package com.sunsh1ne;

import com.sunsh1ne.model.Transaction;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.StringReader;
import java.util.List;

import static com.sunsh1ne.TransactionCSVReader.loadFromUrl;
import static com.sunsh1ne.TransactionCSVReader.parse;

public class TransactionCSVReaderTest {

    @Test
    public void testParseValidCSV() throws Exception {
        String csvData = """
                01-01-2025,1000.0,Income
                15-01-2025,-250.0,Expense
                20-01-2025,-1500.0,Expense
                """;

        List<Transaction> transactions = parse(new BufferedReader(new StringReader(csvData)));

        Assertions.assertEquals(3, transactions.size());

        Assertions.assertEquals("01-01-2025", transactions.get(0).getDate());
        Assertions.assertEquals(1000.0, transactions.get(0).getAmount());
        Assertions.assertEquals("Income", transactions.get(0).getDescription());

        Assertions.assertEquals("15-01-2025", transactions.get(1).getDate());
        Assertions.assertEquals(-250.0, transactions.get(1).getAmount());
        Assertions.assertEquals("Expense", transactions.get(1).getDescription());
    }

    @Test
    public void testParseCSVWithEmptyLines() throws Exception {
        String csvData = """
                01-01-2025,1000.0,Income
                
                20-01-2025,-1500.0,Expense
                """;

        List<Transaction> transactions = parse(new BufferedReader(new StringReader(csvData)));

        Assertions.assertEquals(2, transactions.size());
    }

    @Test
    public void testLoadFromUrlInvalidUrl() {
        List<Transaction> transactions = loadFromUrl("htt://invalid-url");

        Assertions.assertTrue(transactions.isEmpty(), "Should return empty list for invalid URL");
    }
}
