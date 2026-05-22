package harshal.temkar.multidb.document.service;

import harshal.temkar.multidb.common.constants.AppConstants;
import harshal.temkar.multidb.common.exception.ResourceNotFoundException;
import harshal.temkar.multidb.document.dto.DocumentRequest;
import harshal.temkar.multidb.document.dto.DocumentResponse;
import harshal.temkar.multidb.document.entity.DocumentEntity;
import harshal.temkar.multidb.document.mapper.DocumentMapper;
import harshal.temkar.multidb.document.repository.DocumentRepository;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** CRUD service for documents, bound to the document DB transaction manager. */
@Service
@RequiredArgsConstructor
@Transactional(transactionManager = AppConstants.DOCUMENT_TX)
public class DocumentService {

    private final DocumentRepository repository;
    private final DocumentMapper mapper;

    /** Insert a new document; stamps {@code createdAt} on the server side. */
    public DocumentResponse create(DocumentRequest request) {
        DocumentEntity entity = mapper.toEntity(request);
        entity.setCreatedAt(Instant.now());
        return mapper.toResponse(repository.save(entity));
    }

    @Transactional(readOnly = true, transactionManager = AppConstants.DOCUMENT_TX)
    public List<DocumentResponse> findAll() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true, transactionManager = AppConstants.DOCUMENT_TX)
    public DocumentResponse findById(Long id) {
        return mapper.toResponse(loadOrThrow(id));
    }

    /** Bulk lookup helper, used by the integration layer. */
    @Transactional(readOnly = true, transactionManager = AppConstants.DOCUMENT_TX)
    public List<DocumentResponse> findByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return repository.findByIdIn(ids).stream().map(mapper::toResponse).toList();
    }

    public DocumentResponse update(Long id, DocumentRequest request) {
        DocumentEntity entity = loadOrThrow(id);
        mapper.update(request, entity);
        return mapper.toResponse(repository.save(entity));
    }

    public void delete(Long id) {
        repository.delete(loadOrThrow(id));
    }

    private DocumentEntity loadOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of(AppConstants.ERR_DOC_NOT_FOUND, id));
    }
}
