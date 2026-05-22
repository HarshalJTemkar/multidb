package harshal.temkar.multidb.integration.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import harshal.temkar.multidb.common.enums.DocumentType;
import harshal.temkar.multidb.common.exception.GlobalExceptionHandler;
import harshal.temkar.multidb.common.exception.ResourceNotFoundException;
import harshal.temkar.multidb.document.dto.DocumentResponse;
import harshal.temkar.multidb.integration.dto.UserDocumentRequest;
import harshal.temkar.multidb.integration.dto.UserDocumentResponse;
import harshal.temkar.multidb.integration.service.UserDocumentService;
import harshal.temkar.multidb.profile.dto.UserResponse;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = UserDocumentController.class)
@Import(GlobalExceptionHandler.class)
class UserDocumentControllerTest {

    private static final String BASE = "/api/v1/integration/user-docs";

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @MockBean UserDocumentService service;

    private UserDocumentResponse sample() {
        UserResponse user = new UserResponse(7L, "alice", "a@x.io", "Alice", 1L);
        DocumentResponse doc = new DocumentResponse(11L, "spec", "d", DocumentType.PDF, "s://x", Instant.now());
        return new UserDocumentResponse(100L, user, doc, Instant.now());
    }

    @Test
    void create_returns201_andStitchedBody() throws Exception {
        when(service.create(any())).thenReturn(sample());
        UserDocumentRequest req = new UserDocumentRequest(7L, 11L);

        mvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(100))
                .andExpect(jsonPath("$.data.user.id").value(7))
                .andExpect(jsonPath("$.data.document.id").value(11));
    }

    @Test
    void create_badRequest_whenValidationFails() throws Exception {
        // both fields null → @NotNull violation
        UserDocumentRequest bad = new UserDocumentRequest(null, null);
        mvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(bad)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findAll_returns200() throws Exception {
        when(service.findAll()).thenReturn(List.of(sample()));
        mvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(100));
    }

    @Test
    void findById_returns200() throws Exception {
        when(service.findById(100L)).thenReturn(sample());
        mvc.perform(get(BASE + "/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(100));
    }

    @Test
    void findById_returns404_whenMissing() throws Exception {
        when(service.findById(404L))
                .thenThrow(new ResourceNotFoundException("not found"));
        mvc.perform(get(BASE + "/404"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findByUser_returns200() throws Exception {
        when(service.findByUserId(7L)).thenReturn(List.of(sample()));
        mvc.perform(get(BASE + "/by-user/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].user.id").value(7));
    }

    @Test
    void delete_returns200() throws Exception {
        doNothing().when(service).delete(100L);
        mvc.perform(delete(BASE + "/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Deleted"));
    }

    @Test
    void delete_returns404_whenMissing() throws Exception {
        doThrow(new ResourceNotFoundException("missing")).when(service).delete(404L);
        mvc.perform(delete(BASE + "/404"))
                .andExpect(status().isNotFound());
    }
}
