package harshal.temkar.multidb.document.dto;

import harshal.temkar.multidb.common.enums.DocumentType;
import java.time.Instant;

/** Read model for documents. */
public record DocumentResponse(
        Long id,
        String title,
        String description,
        DocumentType type,
        String storageUri,
        Instant createdAt
) { }
