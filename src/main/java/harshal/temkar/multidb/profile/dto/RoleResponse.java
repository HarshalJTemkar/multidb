package harshal.temkar.multidb.profile.dto;

import harshal.temkar.multidb.common.enums.RoleType;

/** Read model for role endpoints. */
public record RoleResponse(Long id, RoleType name, String description) { }
