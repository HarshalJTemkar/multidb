package harshal.temkar.multidb.integration.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import harshal.temkar.multidb.common.enums.DocumentType;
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
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserDocumentServiceTest {

    @Mock UserDocumentRepository repository;
    @Mock UserService userService;
    @Mock DocumentService documentService;

    @InjectMocks UserDocumentService service;

    private static final Instant FIXED = Instant.parse("2026-05-22T10:15:30Z");

    private UserResponse user() {
        return new UserResponse(7L, "alice", "a@x.io", "Alice", 1L);
    }

    private DocumentResponse doc() {
        return new DocumentResponse(11L, "spec", "d", DocumentType.PDF, "s://x", FIXED);
    }

    private UserDocumentEntity entity() {
        return UserDocumentEntity.builder()
                .id(100L).userId(7L).documentId(11L).createdAt(FIXED).build();
    }

    @Test
    void create_persistsAndStitches() {
        UserDocumentRequest req = new UserDocumentRequest(7L, 11L);
        when(userService.findById(7L)).thenReturn(user());
        when(documentService.findById(11L)).thenReturn(doc());

        ArgumentCaptor<UserDocumentEntity> captor = ArgumentCaptor.forClass(UserDocumentEntity.class);
        when(repository.save(captor.capture())).thenAnswer(inv -> {
            UserDocumentEntity e = inv.getArgument(0);
            e.setId(100L);
            return e;
        });

        UserDocumentResponse res = service.create(req);

        assertThat(res.id()).isEqualTo(100L);
        assertThat(res.user().id()).isEqualTo(7L);
        assertThat(res.document().id()).isEqualTo(11L);
        assertThat(res.createdAt()).isNotNull();

        UserDocumentEntity saved = captor.getValue();
        assertThat(saved.getUserId()).isEqualTo(7L);
        assertThat(saved.getDocumentId()).isEqualTo(11L);
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void create_propagatesUserNotFound() {
        when(userService.findById(7L))
                .thenThrow(new ResourceNotFoundException("user missing"));

        assertThatThrownBy(() -> service.create(new UserDocumentRequest(7L, 11L)))
                .isInstanceOf(ResourceNotFoundException.class);

        verifyNoInteractions(documentService, repository);
    }

    @Test
    void create_propagatesDocumentNotFound() {
        when(userService.findById(7L)).thenReturn(user());
        when(documentService.findById(11L))
                .thenThrow(new ResourceNotFoundException("doc missing"));

        assertThatThrownBy(() -> service.create(new UserDocumentRequest(7L, 11L)))
                .isInstanceOf(ResourceNotFoundException.class);

        verifyNoInteractions(repository);
    }

    @Test
    void findAll_stitchesEachRow() {
        when(repository.findAll()).thenReturn(List.of(entity()));
        when(userService.findById(7L)).thenReturn(user());
        when(documentService.findById(11L)).thenReturn(doc());

        List<UserDocumentResponse> all = service.findAll();

        assertThat(all).hasSize(1);
        assertThat(all.get(0).user().username()).isEqualTo("alice");
        assertThat(all.get(0).document().title()).isEqualTo("spec");
    }

    @Test
    void findById_returnsStitched() {
        when(repository.findById(100L)).thenReturn(Optional.of(entity()));
        when(userService.findById(7L)).thenReturn(user());
        when(documentService.findById(11L)).thenReturn(doc());

        UserDocumentResponse res = service.findById(100L);

        assertThat(res.id()).isEqualTo(100L);
        assertThat(res.user().id()).isEqualTo(7L);
        assertThat(res.document().id()).isEqualTo(11L);
    }

    @Test
    void findById_missing_throws() {
        when(repository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(404L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("404");
    }

    @Test
    void findByUserId_returnsListStitchedWithUserOnce() {
        when(userService.findById(7L)).thenReturn(user());
        when(repository.findByUserId(7L)).thenReturn(List.of(entity()));
        when(documentService.findById(11L)).thenReturn(doc());

        List<UserDocumentResponse> res = service.findByUserId(7L);

        assertThat(res).hasSize(1);
        assertThat(res.get(0).user().id()).isEqualTo(7L);
        assertThat(res.get(0).document().id()).isEqualTo(11L);
    }

    @Test
    void findByUserId_userMissing_throws() {
        when(userService.findById(7L))
                .thenThrow(new ResourceNotFoundException("missing"));

        assertThatThrownBy(() -> service.findByUserId(7L))
                .isInstanceOf(ResourceNotFoundException.class);

        verifyNoInteractions(repository, documentService);
    }

    @Test
    void delete_existing_callsRepository() {
        UserDocumentEntity e = entity();
        when(repository.findById(100L)).thenReturn(Optional.of(e));

        service.delete(100L);

        verify(repository).delete(e);
    }

    @Test
    void delete_missing_throws() {
        when(repository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(404L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(repository, org.mockito.Mockito.never()).delete(any());
    }
}
