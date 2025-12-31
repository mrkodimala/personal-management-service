package org.personal.management.domains.expenses.respository;

import org.personal.management.models.FileProcessingStatus;
import org.personal.management.models.UploadedStatementMetadata;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface UploadedStatementMetadataRepository
        extends MongoRepository<UploadedStatementMetadata, String> {

    List<UploadedStatementMetadata> findByProcessingStatusIn(
            List<FileProcessingStatus> processingStatus);

    Optional<UploadedStatementMetadata> findByFileId(String fileId);
}