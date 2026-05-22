package harshal.temkar.multidb.profile.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload to create or update a user.
 *
 * @param username unique login name (required, 3-80 chars)
 * @param email    valid email address
 * @param fullName display name
 * @param roleId   FK to {@code roles} table (nullable for guest)
 */
public record UserRequest(
        @NotBlank @Size(min = 3, max = 80) String username,
        @NotBlank @Email String email,
        @Size(max = 160) String fullName,
        Long roleId
) { }
