package harshal.temkar.multidb.common.constants;

/**
 * Centralised string / numeric constants. Prevents magic literals and keeps
 * URLs, header names, and error messages in a single place (Sonar friendly).
 */
public final class AppConstants {

    private AppConstants() {
        // utility class
    }

    // ---- Base API paths -----------------------------------------------------
    public static final String API_ROOT          = "/api/v1";
    public static final String PROFILE_BASE      = API_ROOT + "/profile";
    public static final String DOCUMENT_BASE     = API_ROOT + "/documents";
    public static final String INTEGRATION_BASE  = API_ROOT + "/integration";

    public static final String USERS_PATH        = "/users";
    public static final String ROLES_PATH        = "/roles";
    public static final String DOCS_PATH         = "/docs";
    public static final String USER_DOCS_PATH    = "/user-docs";
    public static final String BY_ID             = "/{id}";
    public static final String BY_USER_ID        = "/by-user/{userId}";

    // ---- Property prefixes --------------------------------------------------
    public static final String PROFILE_PROPS_PREFIX  = "app.datasource.profile";
    public static final String DOCUMENT_PROPS_PREFIX = "app.datasource.document";

    // ---- Persistence units --------------------------------------------------
    public static final String PROFILE_PU  = "profilePU";
    public static final String DOCUMENT_PU = "documentPU";

    // ---- Bean names ---------------------------------------------------------
    public static final String PROFILE_DS  = "profileDataSource";
    public static final String DOCUMENT_DS = "documentDataSource";
    public static final String PROFILE_EMF  = "profileEntityManagerFactory";
    public static final String DOCUMENT_EMF = "documentEntityManagerFactory";
    public static final String PROFILE_TX   = "profileTransactionManager";
    public static final String DOCUMENT_TX  = "documentTransactionManager";

    // ---- Entity / Repository scan packages ----------------------------------
    public static final String PROFILE_ENTITY_PKG  = "harshal.temkar.multidb.profile.entity";
    public static final String PROFILE_REPO_PKG    = "harshal.temkar.multidb.profile.repository";
    public static final String DOCUMENT_ENTITY_PKG = "harshal.temkar.multidb.document.entity";
    public static final String DOCUMENT_REPO_PKG   = "harshal.temkar.multidb.document.repository";
    public static final String INTEGRATION_ENTITY_PKG = "harshal.temkar.multidb.integration.entity";
    public static final String INTEGRATION_REPO_PKG   = "harshal.temkar.multidb.integration.repository";

    // ---- Error messages -----------------------------------------------------
    public static final String ERR_USER_NOT_FOUND     = "User not found with id: %d";
    public static final String ERR_ROLE_NOT_FOUND     = "Role not found with id: %d";
    public static final String ERR_DOC_NOT_FOUND      = "Document not found with id: %d";
    public static final String ERR_USER_DOC_NOT_FOUND = "User-Document mapping not found with id: %d";
}
