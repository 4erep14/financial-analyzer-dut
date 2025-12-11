package com.sunsh1ne;

import com.sunsh1ne.model.Transaction;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public abstract class TransactionCSVReader {
    private TransactionCSVReader() {}

    public static List<Transaction> parse(BufferedReader reader) throws IOException {
        List<Transaction> transactions = new ArrayList<>();
        String line;

        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) continue;

            String[] values = line.split(",");

            Transaction transaction = new Transaction(
                    values[0],
                    Double.parseDouble(values[1]),
                    values[2]
            );
            transactions.add(transaction);
        }
        return transactions;
    }

    public static List<Transaction> loadFromUrl(String urlString) {
        try {
            URL url = URI.create(urlString).toURL();

            try (var reader = new BufferedReader(
                    new InputStreamReader(url.openStream(), StandardCharsets.UTF_8))) {

                return parse(reader);
            }
        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
            return List.of();
        }
    }
}
