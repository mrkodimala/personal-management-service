package org.personal.management.dtos.expenses;

import lombok.Data;
import org.personal.management.models.TransactionType;

import java.math.BigDecimal;
import java.util.List;

@Data
public class SplitTransactionRequest {

    /** Parent unprocessed transaction id */
    private String parentTransactionId;

    /** Split child transactions */
    private List<SplitChildTransaction> splits;

    @Data
    public static class SplitChildTransaction {
        private String category;
        private String subCategory;
        private String additionalData;
        private BigDecimal amount;
        private TransactionType type; // DEBIT / CREDIT
    }
}

