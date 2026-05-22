package harshal.temkar.multidb.integration.dto;

import harshal.temkar.multidb.document.dto.DocumentResponse;
import harshal.temkar.multidb.profile.dto.UserResponse;
import java.time.Instant;

/**
 * Read model that stitches together a {@link UserResponse} fetched from the
 * profile DB and a {@link DocumentResponse} fetched from the document DB.
 */
public record UserDocumentResponse(
        Long id,
        UserResponse user,
        DocumentResponse document,
        Instant createdAt
) { }
