package org.personal.management.domains.expenses.service;

import com.mongodb.client.gridfs.GridFSBucket;
import com.mongodb.client.gridfs.model.GridFSFile;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.bson.types.ObjectId;
import org.personal.management.domains.expenses.respository.UploadedStatementMetadataRepository;
import org.personal.management.domains.expenses.utils.HDFCBankStatementExcelParser;
import org.personal.management.domains.expenses.utils.OldDataExtractor;
import org.personal.management.domains.expenses.utils.UnprocessedTransactionUtil;
import org.personal.management.models.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BankStatementStorageService {

    private final GridFsTemplate gridFsTemplate;
    private final GridFSBucket gridFSBucket;
    private final HDFCBankStatementExcelParser parser;
    private final UploadedStatementMetadataRepository metadataRepository;
    private final UnprocessedTransactionService unprocessedTransactionService;
    private final MonthlyTransactionService monthlyTransactionService;

    public UploadedStatementMetadata store(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {

            final String gridFsFileId = gridFsTemplate.store(
                    inputStream,
                    file.getOriginalFilename(),
                    file.getContentType()
            ).toString();

            String extension = StringUtils.upperCase(FilenameUtils.getExtension(
                    file.getOriginalFilename()));

            UploadedStatementMetadata metadata =
                    UploadedStatementMetadata.builder()
                            .fileId(gridFsFileId)
                            .fileName(file.getOriginalFilename())
                            .fileType(extension)
                            .processingStatus(FileProcessingStatus.NOT_PROCESSED)
                            .build();

            return metadataRepository.save(metadata);
        } catch (Exception e) {
            throw new RuntimeException("Failed to store file", e);
        }
    }

    public List<UploadedStatementMetadata> getBankStatements(
            final List<FileProcessingStatus> processingStatuses) {

        return metadataRepository.findByProcessingStatusIn(processingStatuses);
    }

    public List<Transaction> extractTransactions(final String fileId) {

        final Query query = new Query();
        query.addCriteria(Criteria.where("_id").is(new ObjectId(fileId)));
        GridFSFile gridFSFile = gridFsTemplate.findOne(query);

        if (gridFSFile == null) {
            throw new IllegalArgumentException("File not found for id: " + fileId);
        }
        Optional<UploadedStatementMetadata> uploadedStatementMetadata = metadataRepository
                .findByFileId(fileId);

        try (InputStream inputStream = gridFSBucket.openDownloadStream(gridFSFile.getObjectId())) {
            if(uploadedStatementMetadata.isPresent() && "CSV".equals(uploadedStatementMetadata.get().getFileType())) {
                return OldDataExtractor.processCsv(inputStream);
            }
            return parser.parse(inputStream);
        } catch (Exception e) {
            throw new RuntimeException("Failed to extract transactions", e);
        }
    }

    public UploadedStatementMetadata markFileAsCompleted(final String fileId) {
        final Optional<UploadedStatementMetadata> uploadedStatementMetadata = metadataRepository
                .findByFileId(fileId);
        if(uploadedStatementMetadata.isEmpty()) {
            throw new IllegalArgumentException("File not found " + fileId);
        }
        uploadedStatementMetadata.get().setProcessingStatus(FileProcessingStatus.COMPLETED);
        return metadataRepository.save(uploadedStatementMetadata.get());
    }

    public List<UnprocessedTransaction> commitTransactions(final String fileId) {
        final List<UnprocessedTransaction> unprocessedTransactions =
                unprocessedTransactionService.fetchUnprocessedTransactions(fileId);
        final List<UnprocessedTransaction> filteredList =
                unprocessedTransactions.stream()
                        .filter(UnprocessedTransactionUtil::isTransactionReadyForCommit)
                        .filter(txn -> BooleanUtils.isNotTrue(txn.getRequiresSplitting()))
                        .collect(Collectors.toList());

        final Set<String> committedHashIds = monthlyTransactionService
                .commitFromUnprocessed(filteredList);
        unprocessedTransactionService.commitProcessTransactions(committedHashIds);
        return unprocessedTransactionService.fetchUnprocessedTransactions(fileId);
    }
}

