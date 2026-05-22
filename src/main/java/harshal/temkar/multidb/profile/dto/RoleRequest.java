package harshal.temkar.multidb.profile.dto;

import harshal.temkar.multidb.common.enums.RoleType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Request payload for creating / updating a role. */
public record RoleRequest(
        @NotNull RoleType name,
        @Size(max = 255) String description
) { }
