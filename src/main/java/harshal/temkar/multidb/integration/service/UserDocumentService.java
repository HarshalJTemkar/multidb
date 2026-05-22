package harshal.temkar.multidb.integration.service;

import harshal.temkar.multidb.common.constants.AppConstants;
import harshal.temkar.multidb.common.exception.ResourceNotFoundException;
import harshal.temkar.multidb.document.dto.DocumentResponse;
import harshal.temkar.multidb.document.service.DocumentService;
import harshal.temkar.multidb.integration.dto.UserDocumentRequest;
import harshal.temkar.multidb.integration.dto.UserDocumentResponse;
import harshal.temkar.multidb.integration.entity.UserDocumentEntity;
import harshal.temkar.multidb.integration.repository.UserDocumentRepository;
import harshal.temkar.multidb.profile.dto.UserResponse;
import harshal.temkar.multidb.profile.service.UserService;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration service that owns the {@code user_document} table on the
 * document DB and stitches in {@link UserResponse} data fetched from the
 * profile DB at read time. There is no DB-level join because the two
 * datasources are independent — the join is performed in Java.
 *
 * <p>Transactions are bound to the <b>document</b> transaction manager
 * because that is where the persistent {@link UserDocumentEntity} lives.</p>
 */
@Service
@RequiredArgsConstructor
@Transactional(transactionManager = AppConstants.DOCUMENT_TX)
public class UserDocumentService {

    private final UserDocumentRepository repository;
    private final UserService userService;
    private final DocumentService documentService;

    /**
     * Persist a new {@code (userId, documentId)} association. The existence
     * of both sides is validated by delegating to the respective services,
     * which raise {@link ResourceNotFoundException} when missing.
     */
    public UserDocumentResponse create(UserDocumentRequest request) {
        // Validate cross-DB references up-front so we never persist orphans.
        UserResponse user = userService.findById(request.userId());
        DocumentResponse document = documentService.findById(request.documentId());

        UserDocumentEntity entity = UserDocumentEntity.builder()
                .userId(request.userId())
                .documentId(request.documentId())
                .createdAt(Instant.now())
                .build();

        UserDocumentEntity saved = repository.save(entity);
        return new UserDocumentResponse(saved.getId(), user, document, saved.getCreatedAt());
    }

    /** Return all mappings, stitching user + document for each row. */
    @Transactional(readOnly = true, transactionManager = AppConstants.DOCUMENT_TX)
    public List<UserDocumentResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    /** Return a single mapping by its primary key. */
    @Transactional(readOnly = true, transactionManager = AppConstants.DOCUMENT_TX)
    public UserDocumentResponse findById(Long id) {
        return toResponse(loadOrThrow(id));
    }

    /** Return every document linked to the given user, stitched. */
    @Transactional(readOnly = true, transactionManager = AppConstants.DOCUMENT_TX)
    public List<UserDocumentResponse> findByUserId(Long userId) {
        // Touch the user so a missing user produces a 404 instead of an empty list.
        UserResponse user = userService.findById(userId);
        List<UserDocumentEntity> rows = repository.findByUserId(userId);
        return rows.stream()
                .map(row -> new UserDocumentResponse(
                        row.getId(),
                        user,
                        documentService.findById(row.getDocumentId()),
                        row.getCreatedAt()))
                .toList();
    }

    /** Remove a mapping by id. */
    public void delete(Long id) {
        repository.delete(loadOrThrow(id));
    }

    // ------------------------------------------------------------------ helpers

    private UserDocumentResponse toResponse(UserDocumentEntity entity) {
        UserResponse user = userService.findById(entity.getUserId());
        DocumentResponse document = documentService.findById(entity.getDocumentId());
        return new UserDocumentResponse(entity.getId(), user, document, entity.getCreatedAt());
    }

    private UserDocumentEntity loadOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of(AppConstants.ERR_USER_DOC_NOT_FOUND, id));
    }
}
