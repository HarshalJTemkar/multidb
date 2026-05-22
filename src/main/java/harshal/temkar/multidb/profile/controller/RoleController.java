package harshal.temkar.multidb.profile.controller;

import harshal.temkar.multidb.common.constants.AppConstants;
import harshal.temkar.multidb.common.dto.ApiResponse;
import harshal.temkar.multidb.profile.dto.RoleRequest;
import harshal.temkar.multidb.profile.dto.RoleResponse;
import harshal.temkar.multidb.profile.service.RoleService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoints for {@code /api/v1/profile/roles}. */
@RestController
@RequestMapping(AppConstants.PROFILE_BASE + AppConstants.ROLES_PATH)
@RequiredArgsConstructor
public class RoleController {

    private final RoleService service;

    @PostMapping
    public ResponseEntity<ApiResponse<RoleResponse>> create(@Valid @RequestBody RoleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(service.create(request), "Created"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RoleResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.ok(service.findAll()));
    }

    @GetMapping(AppConstants.BY_ID)
    public ResponseEntity<ApiResponse<RoleResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(service.findById(id)));
    }

    @PutMapping(AppConstants.BY_ID)
    public ResponseEntity<ApiResponse<RoleResponse>> update(@PathVariable Long id,
                                                            @Valid @RequestBody RoleRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(service.update(id, request), "Updated"));
    }

    @DeleteMapping(AppConstants.BY_ID)
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Deleted"));
    }
}
