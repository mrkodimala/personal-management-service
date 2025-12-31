package org.personal.management.domains.expenses.utils;

import lombok.RequiredArgsConstructor;
import org.personal.management.domains.expenses.respository.MonthlyTransactionRepository;
import org.personal.management.dtos.expenses.MonthlyExpenseSummaryResponse;
import org.personal.management.models.MonthlyTransaction;
import org.personal.management.models.TransactionType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public class MonthlyExpenseSummaryUtil {

    private static final Set<String> INVESTMENT_CATEGORIES = Set.of(
            "Investing",
            "Savings Account"
    );

    private static final Set<String> SPENDING_CATEGORIES = Set.of(
            "Life Style",
            "Groceries",
            "Shopping"
    );

    private static final Set<String> HOUSE_RENT = Set.of("Rent House");
    private static final Set<String> EMI_CATEGORY = Set.of("EMI");

    public static MonthlyExpenseSummaryResponse getMonthlySummary(final String monthId,
                                                           final List<MonthlyTransaction> transactions) {


        BigDecimal totalCredits = BigDecimal.ZERO;
        BigDecimal totalDebits = BigDecimal.ZERO;
        BigDecimal investmentCredits = BigDecimal.ZERO;
        BigDecimal investmentDebits = BigDecimal.ZERO;
        BigDecimal spendingCredits = BigDecimal.ZERO;
        BigDecimal spendingDebits = BigDecimal.ZERO;
        BigDecimal emiCredits = BigDecimal.ZERO;
        BigDecimal emiDebits = BigDecimal.ZERO;
        BigDecimal rentalHouseCredits = BigDecimal.ZERO;
        BigDecimal rentalHouseDebits = BigDecimal.ZERO;

        for (MonthlyTransaction tx : transactions) {

            boolean isCredit = tx.getType() == TransactionType.CREDIT;
            BigDecimal amount = tx.getAmount();

            // Global totals
            if (isCredit) {
                totalCredits = totalCredits.add(amount);
            } else {
                totalDebits = totalDebits.add(amount);
            }

            // Investment categories
            if (INVESTMENT_CATEGORIES.contains(tx.getCategory())) {
                if (isCredit) {
                    investmentCredits = investmentCredits.add(amount);
                } else {
                    investmentDebits = investmentDebits.add(amount);
                }
            }

            // Spending categories
            if (SPENDING_CATEGORIES.contains(tx.getCategory())) {
                if (isCredit) {
                    spendingCredits = spendingCredits.add(amount);
                } else {
                    spendingDebits = spendingDebits.add(amount);
                }
            }

            if(HOUSE_RENT.contains(tx.getCategory())) {
                if(isCredit) {
                    rentalHouseCredits = rentalHouseCredits.add(amount);
                } else {
                    rentalHouseDebits = rentalHouseDebits.add(amount);
                }
            }

            if(EMI_CATEGORY.contains(tx.getCategory())) {
                if(isCredit) {
                    emiCredits = emiCredits.add(amount);
                } else {
                    emiDebits = emiDebits.add(amount);
                }
            }
        }

        return MonthlyExpenseSummaryResponse.builder()
                .monthId(monthId)
                .totalSavingsBalance(totalCredits.subtract(totalDebits))
                .totalInvestments(investmentDebits.subtract(investmentCredits))
                .totalSpendings(spendingDebits.subtract(spendingCredits))
                .totalRent(rentalHouseDebits.subtract(rentalHouseCredits))
                .totalEMIs(emiDebits.subtract(emiCredits))
                .build();
    }
}

