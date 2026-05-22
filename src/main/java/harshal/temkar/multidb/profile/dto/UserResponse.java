package harshal.temkar.multidb.profile.dto;

/** Read model returned by user endpoints. */
public record UserResponse(
        Long id,
        String username,
        String email,
        String fullName,
        Long roleId
) { }
