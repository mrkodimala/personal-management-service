package org.personal.management.domains.expenses.service;

import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.personal.management.domains.expenses.respository.UnprocessedTransactionRepository;
import org.personal.management.dtos.expenses.SplitTransactionRequest;
import org.personal.management.models.UnprocessedTransaction;
import org.personal.management.models.UnprocessedTransactionStatus;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UnprocessedTransactionService {

    private final UnprocessedTransactionRepository unprocessedTransactionRepository;

    public List<UnprocessedTransaction> fetchUnprocessedTransactions(final String fileId) {
        return unprocessedTransactionRepository.findByFileIdAndTransactionStatusIn(fileId,
                List.of(UnprocessedTransactionStatus.NOT_COMMITTED));
    }

    public UnprocessedTransaction update(
            final String id, final UnprocessedTransaction unprocessedTransaction) {

        unprocessedTransaction.setId(id);
        return unprocessedTransactionRepository.save(unprocessedTransaction);
    }

    public void commitProcessTransactions(final Set<String> hashIds) {
        unprocessedTransactionRepository.markAsProcessedByHashIds(hashIds, Instant.now());
    }

    public List<UnprocessedTransaction> getUnprocessedTransactions(
            final UnprocessedTransactionStatus unprocessedTransactionStatus,
            final Boolean requiresSplitting) {
        return unprocessedTransactionRepository.findByRequiresSplitting(requiresSplitting,
                unprocessedTransactionStatus);
    }

    @Transactional
    public void splitTransaction(final SplitTransactionRequest request) {

        UnprocessedTransaction parent =
                unprocessedTransactionRepository.findByIdAndTransactionStatus(
                        request.getParentTransactionId(),
                        UnprocessedTransactionStatus.NOT_COMMITTED
                ).orElseThrow(() ->
                        new IllegalStateException(
                                "Parent transaction not found or already processed"
                        ));

        int index = 1;

        for (SplitTransactionRequest.SplitChildTransaction split
                : request.getSplits()) {

            UnprocessedTransaction child =
                    UnprocessedTransaction.builder()
                            .amount(split.getAmount())
                            .type(split.getType())
                            .category(split.getCategory())
                            .subCategory(split.getSubCategory())
                            .additionalData(split.getAdditionalData())
                            .transactionDate(parent.getTransactionDate())
                            .fileId(parent.getFileId())
                            .remarks(parent.getRemarks() + "-SPLIT-" + index)
                            .transactionId(parent.getTransactionId() + "-SPLIT-" + index)
                            .hashId(generateHash(parent.getHashId(), index))
                            .monthId(parent.getMonthId())
                            .transactionStatus(UnprocessedTransactionStatus.NOT_COMMITTED)
                            .createdDate(Instant.now())
                            .updatedDate(Instant.now())
                            .build();

            unprocessedTransactionRepository.save(child);
            index++;
        }

        // Mark parent as split completed
        unprocessedTransactionRepository.markAsSplitCompleted(parent.getId(), Instant.now());
    }

    private String generateHash(String parentHash, int index) {
        return DigestUtils.sha256Hex(parentHash + "-SPLIT-" + index);
    }
}
