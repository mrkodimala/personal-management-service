package org.personal.management.models;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "monthly_transactions")
public class MonthlyTransaction {

    @Id
    private String id;

    /** Format: MMM-yy (e.g. Jan-25) */
    @Indexed
    private String monthId;

    /** Actual month representation */
    private Date month;

    private String category;
    private String subCategory;

    /** Free text / remarks */
    private String additionalData;

    private BigDecimal amount;

    private TransactionType type;

    @Indexed(unique = true)
    private String groupKey;

    private Set<String> contributingHashIds;

    @CreatedDate
    private Instant createdDate;

    @LastModifiedDate
    private Instant updatedDate;
}

