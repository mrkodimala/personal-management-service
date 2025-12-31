package org.personal.management.domains.expenses.service;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.personal.management.domains.expenses.respository.UnprocessedTransactionRepository;
import org.personal.management.domains.expenses.respository.UploadedStatementMetadataRepository;
import org.personal.management.domains.expenses.utils.HDFCBankStatementExcelParser;
import org.personal.management.domains.expenses.utils.TransactionHashGenerator;
import org.personal.management.models.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionExtractionService {

    private final HDFCBankStatementExcelParser parser;
    private final UnprocessedTransactionRepository transactionRepository;
    private final UploadedStatementMetadataRepository metadataRepository;
    private final BankStatementStorageService bankStatementStorageService;

    public List<Transaction> extractAndStore(String fileId) {

        final UploadedStatementMetadata metadata =
                metadataRepository.findAll().stream()
                        .filter(m -> m.getFileId().equals(fileId))
                        .findFirst()
                        .orElseThrow(() ->
                                new IllegalArgumentException("File metadata not found"));

        if (metadata.getProcessingStatus() == FileProcessingStatus.PROCESSED) {
            throw new IllegalArgumentException("File is already processed");
        }

        final List<Transaction> extracted = bankStatementStorageService.extractTransactions(fileId);
        for (final Transaction tx : extracted) {

            final String hashId = TransactionHashGenerator.generate(
                    tx.getTransactionDate().toInstant(),
                    tx.getRemarks(),
                    tx.getTransactionId());

            if (transactionRepository.existsByHashId(hashId)) {
                continue; // skip duplicates
            }

            final UnprocessedTransaction entity =
                    UnprocessedTransaction.builder()
                            .hashId(hashId)
                            .fileId(fileId)
                            .amount(tx.getAmount())
                            .type(tx.getType())
                            .remarks(tx.getRemarks())
                            .monthId(tx.getMonthId())
                            .transactionId(tx.getTransactionId())
                            .transactionDate(tx.getTransactionDate().toInstant())
                            .createdDate(Instant.now())
                            .transactionStatus(UnprocessedTransactionStatus.NOT_COMMITTED)
                            .build();
            transactionRepository.save(entity);
        }

        metadata.setProcessingStatus(FileProcessingStatus.PROCESSED);
        metadataRepository.save(metadata);
        return extracted;
    }
}
