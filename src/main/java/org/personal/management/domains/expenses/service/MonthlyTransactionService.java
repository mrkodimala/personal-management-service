package org.personal.management.domains.expenses.service;

import lombok.RequiredArgsConstructor;
import org.personal.management.domains.expenses.respository.MonthlyTransactionRepository;
import org.personal.management.domains.expenses.utils.MonthlyExpenseSummaryUtil;
import org.personal.management.domains.expenses.utils.YearlyExpenseSummaryUtil;
import org.personal.management.dtos.expenses.MonthlyExpenseSummaryResponse;
import org.personal.management.dtos.expenses.MonthlyTransactionRequest;
import org.personal.management.models.MonthlyTransaction;
import org.personal.management.models.TransactionType;
import org.personal.management.models.UnprocessedTransaction;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MonthlyTransactionService {

    private final MonthlyTransactionRepository monthlyTransactionRepository;

    public List<MonthlyTransaction> getMonthlyTransactions(String monthId) {
        return monthlyTransactionRepository.findByMonthId(monthId);
    }

    public MonthlyExpenseSummaryResponse getMonthlySummary(final String monthId) {
        return MonthlyExpenseSummaryUtil.getMonthlySummary(monthId,
                monthlyTransactionRepository.findByMonthId(monthId));
    }

    public List<MonthlyExpenseSummaryResponse> getYearlySummary(final String yearId) {
        String yearSuffix = "-" + yearId.substring(2);
        return YearlyExpenseSummaryUtil
                .getYearlySummary(monthlyTransactionRepository.findByYearSuffix(yearSuffix));
    }

    public MonthlyTransaction createMonthlyTransaction(final MonthlyTransactionRequest request) {

        final String groupKey = buildGroupKey(
                request.getMonthId(),
                request.getCategory(),
                request.getSubCategory(),
                request.getAdditionalData(),
                request.getType()
        );


        monthlyTransactionRepository.findByGroupKey(groupKey).ifPresent((t) -> {
                            throw new RuntimeException("Transaction Already Exists");
                        });

        return monthlyTransactionRepository.save(MonthlyTransaction.builder()
                .groupKey(groupKey)
                .monthId(request.getMonthId())
                .month(convertMonthIdToDate(request.getMonthId()))
                .category(request.getCategory())
                .subCategory(request.getSubCategory())
                .additionalData(request.getAdditionalData())
                .type(request.getType())
                .amount(request.getAmount())
                .contributingHashIds(new HashSet<>())
                .build());
    }


    public Set<String> commitFromUnprocessed(final List<UnprocessedTransaction> unprocessedTransactions) {

        // Group unprocessed transactions by groupKey
        Map<String, List<UnprocessedTransaction>> grouped =
                unprocessedTransactions.stream()
                        .collect(Collectors.groupingBy(this::buildGroupKey));

        final Set<String> committedHashIds = new HashSet<>();
        // Process each group independently
        for (Map.Entry<String, List<UnprocessedTransaction>> entry : grouped.entrySet()) {

            String groupKey = entry.getKey();
            List<UnprocessedTransaction> group = entry.getValue();

            UnprocessedTransaction sample = group.get(0);
            final Set<String> newHashIds = new HashSet<>();

            MonthlyTransaction monthlyTransaction = monthlyTransactionRepository.findByGroupKey(groupKey)
                            .orElseGet(() -> createNewMonthlyTransaction(groupKey, sample));

            if (monthlyTransaction.getContributingHashIds() == null) {
                monthlyTransaction.setContributingHashIds(new HashSet<>());
            }

            BigDecimal incrementalAmount = BigDecimal.ZERO;

            for (UnprocessedTransaction tx : group) {

                if (monthlyTransaction.getContributingHashIds()
                        .contains(tx.getHashId())) {
                    continue; // already counted
                }

                incrementalAmount = incrementalAmount.add(tx.getAmount());
                monthlyTransaction.getContributingHashIds().add(tx.getHashId());
                newHashIds.add(tx.getHashId());
            }

            if (incrementalAmount.compareTo(BigDecimal.ZERO) > 0) {
                monthlyTransaction.setAmount(monthlyTransaction.getAmount().add(incrementalAmount));
                monthlyTransactionRepository.save(monthlyTransaction);
                committedHashIds.addAll(newHashIds);
            }
        }
        return committedHashIds;
    }

    /* =========================
       Helper Methods
       ========================= */

    private MonthlyTransaction createNewMonthlyTransaction(
            String groupKey,
            UnprocessedTransaction tx) {

        return MonthlyTransaction.builder()
                .groupKey(groupKey)
                .monthId(tx.getMonthId())
                .month(convertMonthIdToDate(tx.getMonthId()))
                .category(tx.getCategory())
                .subCategory(tx.getSubCategory())
                .additionalData(tx.getAdditionalData())
                .type(tx.getType())
                .amount(BigDecimal.ZERO)
                .contributingHashIds(new HashSet<>())
                .build();
    }

    private String buildGroupKey(UnprocessedTransaction tx) {
        return String.join("|",
                safe(tx.getMonthId()),
                safe(tx.getCategory()),
                safe(tx.getSubCategory()),
                safe(tx.getAdditionalData()),
                safe(tx.getType().name())
        );
    }

    private String buildGroupKey(final String monthId, final String category, final String subCategory,
                                 final String additionalData, final TransactionType transactionType) {
        return String.join("|",
                safe(monthId),
                safe(category),
                safe(subCategory),
                safe(additionalData),
                safe(transactionType.name())
        );
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private Date convertMonthIdToDate(String monthId) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM-yy", Locale.ENGLISH);
            sdf.setLenient(false);
            return sdf.parse(monthId);
        } catch (ParseException e) {
            throw new IllegalArgumentException(
                    "Invalid monthId: " + monthId, e);
        }
    }
}


