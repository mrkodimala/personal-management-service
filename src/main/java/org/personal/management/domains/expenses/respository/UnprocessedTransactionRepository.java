package org.personal.management.domains.expenses.respository;

import org.personal.management.models.UnprocessedTransaction;
import org.personal.management.models.UnprocessedTransactionStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import org.springframework.transaction.TransactionStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface UnprocessedTransactionRepository extends MongoRepository<UnprocessedTransaction, String> {
    boolean existsByHashId(String hashId);
    List<UnprocessedTransaction> findByFileId(String fileId);

    @Query("{'fileId': ?0, 'transactionStatus':{$in: ?1}}")
    List<UnprocessedTransaction> findByFileIdAndTransactionStatusIn(
            String fileId, List<UnprocessedTransactionStatus> transactionStatuses);

    @Query("{ 'hashId': { $in: ?0 }}")
    @Update("{ '$set': { 'transactionStatus': 'COMMITTED', 'updatedDate': ?1 } }")
    void markAsProcessedByHashIds(Set<String> hashIds, Instant updatedDate);

    @Query("{'requiresSplitting': ?0, 'transactionStatus': ?1}")
    List<UnprocessedTransaction> findByRequiresSplitting(final Boolean requiresSplitting,
                                                         final UnprocessedTransactionStatus unprocessedTransactionStatus);

    Optional<UnprocessedTransaction> findByIdAndTransactionStatus(String id, UnprocessedTransactionStatus status);

    @Query("{ '_id': ?0 }")
    @Update("{ '$set': { 'transactionStatus': 'SPLIT_COMPLETED', 'updatedDate': ?1 } }")
    void markAsSplitCompleted(String parentId, Instant updatedDate);

}
