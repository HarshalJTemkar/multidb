package harshal.temkar.multidb.document.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import harshal.temkar.multidb.common.enums.DocumentType;
import harshal.temkar.multidb.common.exception.ResourceNotFoundException;
import harshal.temkar.multidb.document.dto.DocumentRequest;
import harshal.temkar.multidb.document.dto.DocumentResponse;
import harshal.temkar.multidb.document.entity.DocumentEntity;
import harshal.temkar.multidb.document.mapper.DocumentMapper;
import harshal.temkar.multidb.document.repository.DocumentRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DocumentServicesTest {

    // ===== DocumentService ==================================================

    @Mock DocumentRepository documentRepository;
    @Mock DocumentMapper documentMapper;
    @InjectMocks DocumentService documentService;

    private DocumentEntity doc() {
        return DocumentEntity.builder().id(1L).title("t").type(DocumentType.PDF).createdAt(Instant.now()).build();
    }
    private DocumentResponse docResponse() {
        return new DocumentResponse(1L, "t", null, DocumentType.PDF, null, Instant.now());
    }

    @Test
    void doc_full_crud_paths() {
        DocumentRequest req = new DocumentRequest("t", "d", DocumentType.PDF, "s://x");
        DocumentEntity entity = doc();
        when(documentMapper.toEntity(req)).thenReturn(entity);
        when(documentRepository.save(any())).thenReturn(entity);
        when(documentMapper.toResponse(entity)).thenReturn(docResponse());

        DocumentResponse created = documentService.create(req);
        assertThat(created.title()).isEqualTo("t");
        assertThat(entity.getCreatedAt()).isNotNull();

        when(documentRepository.findAll()).thenReturn(List.of(entity));
        assertThat(documentService.findAll()).hasSize(1);

        when(documentRepository.findById(1L)).thenReturn(Optional.of(entity));
        assertThat(documentService.findById(1L).id()).isEqualTo(1L);

        when(documentRepository.findByIdIn(List.of(1L))).thenReturn(List.of(entity));
        assertThat(documentService.findByIds(List.of(1L))).hasSize(1);

        // null/empty list short-circuits without hitting the repo
        assertThat(documentService.findByIds(null)).isEmpty();
        assertThat(documentService.findByIds(List.of())).isEmpty();

        documentService.update(1L, req);
        verify(documentMapper).update(req, entity);

        documentService.delete(1L);
        verify(documentRepository).delete(entity);
    }

    @Test
    void doc_findById_missing_throws() {
        when(documentRepository.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> documentService.findById(9L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void doc_update_missing_throws() {
        when(documentRepository.findById(9L)).thenReturn(Optional.empty());
        DocumentRequest req = new DocumentRequest("t", null, DocumentType.PDF, null);
        assertThatThrownBy(() -> documentService.update(9L, req))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void doc_delete_missing_throws() {
        when(documentRepository.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> documentService.delete(9L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

}
