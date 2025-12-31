package org.personal.management.domains.expenses.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;

public class TransactionHashGenerator {

    public static String generate(final Instant transactionDate, final String remarks,
                                  final String referenceId) {
        try {
            String input = transactionDate.toString() + "|" + referenceId + "|" + remarks;

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));

            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate transaction hash", e);
        }
    }
}
