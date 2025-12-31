package org.personal.management.domains.expenses.utils;

import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.personal.management.models.Transaction;
import org.personal.management.models.TransactionType;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

public class OldDataExtractor {

    public static List<Transaction> processCsv(final InputStream inputStream) throws Exception {

        final List<Transaction> transactions = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {

            String line;
            boolean header = true;
            while ((line = reader.readLine()) != null) {

                if (header) {
                    header = false;
                    continue;
                }

                String[] parts = line.split(",");

                /*
                 CSV Format:
                 Month,Year,Remarks,Debit/Credit,Amount
                */
                String month = parts[0].trim();
                int year = Integer.parseInt(parts[1].trim());
                String remarks = parts[2].trim();
                String dc = parts[3].trim();
                double amount = Double.parseDouble(parts[4].trim());

                TransactionType type =
                        dc.equalsIgnoreCase("Debit")
                                ? TransactionType.DEBIT
                                : TransactionType.CREDIT;

                Date txDate = new SimpleDateFormat(
                        "MMM-yyyy", Locale.ENGLISH
                ).parse(month + "-" + year);

                String monthId = StringUtils.capitalize(month) + "-"+
                        StringUtils.substring(String.valueOf(year),2);
                String referenceId =
                        month + "-" + year + "-" + UUID.randomUUID();

                Transaction transaction = Transaction.builder()
                        .amount(BigDecimal.valueOf(amount))
                        .type(type)
                        .remarks(remarks)
                        .monthId(monthId)
                        .transactionId(referenceId)
                        .transactionDate(txDate)
                        .build();
                transactions.add(transaction);
            }
        }
        return transactions;
    }
}
