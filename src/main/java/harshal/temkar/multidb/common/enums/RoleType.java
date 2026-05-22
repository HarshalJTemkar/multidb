package harshal.temkar.multidb.common.enums;

/**
 * Application user role taxonomy. Stored as String in DB for forward-compat.
 */
public enum RoleType {
    ADMIN,
    USER,
    AUDITOR,
    GUEST
}
