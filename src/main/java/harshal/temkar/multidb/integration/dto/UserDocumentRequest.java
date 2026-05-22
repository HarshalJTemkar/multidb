package harshal.temkar.multidb.integration.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Payload to link a user (profile DB) with a document (document DB). */
public record UserDocumentRequest(
        @NotNull @Positive Long userId,
        @NotNull @Positive Long documentId
) { }
