package harshal.temkar.multidb.common.enums;

/**
 * Supported document categories. Stored as String in DB for human-readable
 * persistence and forward compatibility.
 */
public enum DocumentType {
    PDF,
    DOCX,
    XLSX,
    IMAGE,
    OTHER
}
