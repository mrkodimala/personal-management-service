package org.personal.management.domains.expenses.utils;

import org.apache.commons.lang3.StringUtils;
import org.personal.management.models.UnprocessedTransaction;

import java.util.Objects;

public class UnprocessedTransactionUtil {

    public static boolean isTransactionReadyForCommit(
            final UnprocessedTransaction unprocessedTransaction) {

        return StringUtils.isNotBlank(unprocessedTransaction.getCategory())
                && StringUtils.isNotBlank(unprocessedTransaction.getSubCategory())
                && StringUtils.isNotBlank(unprocessedTransaction.getAdditionalData())
                && Objects.nonNull(unprocessedTransaction.getType())
                && StringUtils.isNotBlank(unprocessedTransaction.getMonthId());
    }

    public static String createMonthlyTransactionKey(
            final UnprocessedTransaction unprocessedTransaction) {

        return StringUtils.joinWith(",", unprocessedTransaction.getCategory(),
                unprocessedTransaction.getSubCategory(), unprocessedTransaction.getAdditionalData(),
                unprocessedTransaction.getType());
    }

}
