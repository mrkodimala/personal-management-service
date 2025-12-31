package org.personal.management.models;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "uploaded_statement_metadata")
public class UploadedStatementMetadata {

    @Id
    private String id;

    /** GridFS File ID */
    private String fileId;

    private String fileName;
    private String fileType;

    private FileProcessingStatus processingStatus;

    @CreatedDate
    private Instant createdDate;

    @LastModifiedDate
    private Instant updatedDate;
}
