package harshal.temkar.multidb.document.dto;

import harshal.temkar.multidb.common.enums.DocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Create / update payload for a document. */
public record DocumentRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 1000) String description,
        @NotNull DocumentType type,
        @Size(max = 500) String storageUri
) { }
