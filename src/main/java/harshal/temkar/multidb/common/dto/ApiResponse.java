package harshal.temkar.multidb.common.dto;

import java.time.Instant;
import java.util.List;

/**
 * Generic envelope returned by every controller. Using a Java {@code record}
 * for an immutable, value-based DTO.
 *
 * @param <T>       payload type
 * @param success   whether the request was processed successfully
 * @param message   short human-readable status message
 * @param data      response payload (may be {@code null} for error responses)
 * @param errors    optional list of validation / business errors
 * @param timestamp server timestamp at response creation
 */
public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        List<String> errors,
        Instant timestamp
) {

    /** Successful response carrying a payload. */
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, "OK", data, List.of(), Instant.now());
    }

    /** Successful response with a custom message. */
    public static <T> ApiResponse<T> ok(T data, String message) {
        return new ApiResponse<>(true, message, data, List.of(), Instant.now());
    }

    /** Error response with a message and optional error list. */
    public static <T> ApiResponse<T> error(String message, List<String> errors) {
        return new ApiResponse<>(false, message, null, errors == null ? List.of() : errors, Instant.now());
    }
}
