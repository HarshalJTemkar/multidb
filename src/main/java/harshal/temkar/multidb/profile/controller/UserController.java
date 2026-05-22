package harshal.temkar.multidb.profile.controller;

import harshal.temkar.multidb.common.constants.AppConstants;
import harshal.temkar.multidb.common.dto.ApiResponse;
import harshal.temkar.multidb.profile.dto.UserRequest;
import harshal.temkar.multidb.profile.dto.UserResponse;
import harshal.temkar.multidb.profile.service.UserService;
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

/** REST endpoints for {@code /api/v1/profile/users}. */
@RestController
@RequestMapping(AppConstants.PROFILE_BASE + AppConstants.USERS_PATH)
@RequiredArgsConstructor
public class UserController {

    private final UserService service;

    /** POST – create a user. */
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> create(@Valid @RequestBody UserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(service.create(request), "Created"));
    }

    /** GET – list every user. */
    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.ok(service.findAll()));
    }

    /** GET – find a single user. */
    @GetMapping(AppConstants.BY_ID)
    public ResponseEntity<ApiResponse<UserResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(service.findById(id)));
    }

    /** PUT – update a user. */
    @PutMapping(AppConstants.BY_ID)
    public ResponseEntity<ApiResponse<UserResponse>> update(@PathVariable Long id,
                                                            @Valid @RequestBody UserRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(service.update(id, request), "Updated"));
    }

    /** DELETE – remove a user. */
    @DeleteMapping(AppConstants.BY_ID)
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Deleted"));
    }
}
