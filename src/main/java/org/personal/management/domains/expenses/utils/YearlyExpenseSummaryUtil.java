package org.personal.management.domains.expenses.utils;

import org.personal.management.dtos.expenses.MonthlyExpenseSummaryResponse;
import org.personal.management.models.MonthlyTransaction;
import org.personal.management.models.TransactionType;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class YearlyExpenseSummaryUtil {

    public static List<MonthlyExpenseSummaryResponse> getYearlySummary(
            final List<MonthlyTransaction> monthlyTransactions) {

        Map<String, List<MonthlyTransaction>> byMonth = monthlyTransactions.stream()
                        .collect(Collectors.groupingBy(MonthlyTransaction::getMonthId));

        List<MonthlyExpenseSummaryResponse> response = new ArrayList<>();

        for (String monthId : byMonth.keySet()) {
            response.add(MonthlyExpenseSummaryUtil.getMonthlySummary(monthId, byMonth.get(monthId)));
        }

        response.sort(Comparator.comparing(
                r -> monthOrder(r.getMonthId())
        ));
        return response;
    }
    private static int monthOrder(String monthId) {
        return List.of(
                "Jan","Feb","Mar","Apr","May","Jun",
                "Jul","Aug","Sep","Oct","Nov","Dec"
        ).indexOf(monthId.substring(0, 3));
    }
}
