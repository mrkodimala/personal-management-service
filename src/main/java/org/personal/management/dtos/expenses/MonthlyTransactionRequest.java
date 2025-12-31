package org.personal.management.dtos.expenses;

import lombok.Data;
import org.personal.management.models.TransactionType;

import java.math.BigDecimal;

@Data
public class MonthlyTransactionRequest {
    private String monthId;
    private String category;
    private String subCategory;
    private String additionalData;
    private TransactionType type;
    private BigDecimal amount;
}

