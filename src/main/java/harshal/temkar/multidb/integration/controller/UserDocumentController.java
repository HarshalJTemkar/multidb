package harshal.temkar.multidb.integration.controller;

import harshal.temkar.multidb.common.constants.AppConstants;
import harshal.temkar.multidb.common.dto.ApiResponse;
import harshal.temkar.multidb.integration.dto.UserDocumentRequest;
import harshal.temkar.multidb.integration.dto.UserDocumentResponse;
import harshal.temkar.multidb.integration.service.UserDocumentService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoints exposing the user ↔ document integration layer. */
@RestController
@RequestMapping(AppConstants.INTEGRATION_BASE + AppConstants.USER_DOCS_PATH)
@RequiredArgsConstructor
public class UserDocumentController {

    private final UserDocumentService service;

    /** POST /api/v1/integration/user-docs */
    @PostMapping
    public ResponseEntity<ApiResponse<UserDocumentResponse>> create(
            @Valid @RequestBody UserDocumentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(service.create(request), "Created"));
    }

    /** GET /api/v1/integration/user-docs */
    @GetMapping
    public ResponseEntity<ApiResponse<List<UserDocumentResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.ok(service.findAll()));
    }

    /** GET /api/v1/integration/user-docs/{id} */
    @GetMapping(AppConstants.BY_ID)
    public ResponseEntity<ApiResponse<UserDocumentResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(service.findById(id)));
    }

    /** GET /api/v1/integration/user-docs/by-user/{userId} */
    @GetMapping(AppConstants.BY_USER_ID)
    public ResponseEntity<ApiResponse<List<UserDocumentResponse>>> findByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.ok(service.findByUserId(userId)));
    }

    /** DELETE /api/v1/integration/user-docs/{id} */
    @DeleteMapping(AppConstants.BY_ID)
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Deleted"));
    }
}
