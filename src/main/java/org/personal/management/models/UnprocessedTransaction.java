package org.personal.management.models;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "unprocessed_transactions")
public class UnprocessedTransaction {
    @Id
    private String id;
    private String hashId;
    private String fileId;
    private BigDecimal amount;
    private TransactionType type;
    private String remarks;
    private String transactionId;
    private Instant transactionDate;
    private String monthId;

    private String category;
    private String subCategory;
    private String additionalData;
    private UnprocessedTransactionStatus transactionStatus;
    private Boolean requiresSplitting;

    @CreatedDate
    private Instant createdDate;
    @LastModifiedDate
    private Instant updatedDate;
}

