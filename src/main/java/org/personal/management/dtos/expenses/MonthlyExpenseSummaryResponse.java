package org.personal.management.dtos.expenses;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class MonthlyExpenseSummaryResponse {

    private String monthId;
    private BigDecimal totalSavingsBalance;
    private BigDecimal totalInvestments;
    private BigDecimal totalSpendings;
    private BigDecimal totalEMIs;
    private BigDecimal totalRent;
}

