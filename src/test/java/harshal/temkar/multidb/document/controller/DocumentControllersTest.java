package harshal.temkar.multidb.document.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import harshal.temkar.multidb.common.enums.DocumentType;
import harshal.temkar.multidb.common.exception.GlobalExceptionHandler;
import harshal.temkar.multidb.document.dto.DocumentRequest;
import harshal.temkar.multidb.document.dto.DocumentResponse;
import harshal.temkar.multidb.document.service.DocumentService;

@WebMvcTest(controllers = { DocumentController.class })
@Import(GlobalExceptionHandler.class)
class DocumentControllersTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @MockBean DocumentService documentService;

    @Test
    void doc_endpoints_coverAllCrud() throws Exception {
        DocumentRequest req = new DocumentRequest("title", "d", DocumentType.PDF, "s://x");
        DocumentResponse res = new DocumentResponse(1L, "title", "d", DocumentType.PDF, "s://x", Instant.now());

        when(documentService.create(any())).thenReturn(res);
        when(documentService.findAll()).thenReturn(List.of(res));
        when(documentService.findById(1L)).thenReturn(res);
        when(documentService.update(eq(1L), any())).thenReturn(res);

        mvc.perform(post("/api/v1/documents/docs")
                        .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(req)))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/v1/documents/docs")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/documents/docs/1")).andExpect(status().isOk());
        mvc.perform(put("/api/v1/documents/docs/1")
                        .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(req)))
                .andExpect(status().isOk());
        mvc.perform(delete("/api/v1/documents/docs/1")).andExpect(status().isOk());

        // bad request body (missing required title/type)
        DocumentRequest bad = new DocumentRequest("", null, null, null);
        mvc.perform(post("/api/v1/documents/docs")
                        .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(bad)))
                .andExpect(status().isBadRequest());
    }

}
