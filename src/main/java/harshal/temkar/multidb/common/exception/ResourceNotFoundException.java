package harshal.temkar.multidb.common.exception;

import java.io.Serial;

/**
 * Generic 404 exception. The global handler maps this to HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public ResourceNotFoundException(String message) {
        super(message);
    }

    /**
     * Factory method that formats a templated message with arguments.
     *
     * @param template printf-style template (e.g. "User not found with id: %d")
     * @param args    values that fill in the template placeholders
     * @return a {@link ResourceNotFoundException} with the formatted message
     */
    public static ResourceNotFoundException of(String template, Object... args) {
        return new ResourceNotFoundException(String.format(template, args));
    }
}
