package harshal.temkar.multidb.common;

import static org.assertj.core.api.Assertions.assertThat;

import harshal.temkar.multidb.common.dto.ApiResponse;
import harshal.temkar.multidb.common.enums.DocumentType;
import harshal.temkar.multidb.common.enums.RoleType;
import harshal.temkar.multidb.common.exception.GlobalExceptionHandler;
import harshal.temkar.multidb.common.exception.ResourceNotFoundException;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import org.junit.jupiter.api.Test;

class CommonTypesTest {

    @Test
    void apiResponse_factoriesProduceCorrectShape() {
        ApiResponse<String> ok1 = ApiResponse.ok("x");
        assertThat(ok1.success()).isTrue();
        assertThat(ok1.data()).isEqualTo("x");
        assertThat(ok1.errors()).isEmpty();
        assertThat(ok1.timestamp()).isNotNull();

        ApiResponse<String> ok2 = ApiResponse.ok("x", "msg");
        assertThat(ok2.message()).isEqualTo("msg");

        ApiResponse<String> err1 = ApiResponse.error("bad", List.of("e1"));
        assertThat(err1.success()).isFalse();
        assertThat(err1.errors()).containsExactly("e1");

        ApiResponse<String> err2 = ApiResponse.error("bad", null);
        assertThat(err2.errors()).isEmpty();
    }

    @Test
    void enums_haveExpectedValues() {
        assertThat(RoleType.values()).hasSize(4);
        assertThat(DocumentType.valueOf("PDF")).isEqualTo(DocumentType.PDF);
    }

    @Test
    void resourceNotFoundException_factoryFormatsMessage() {
        ResourceNotFoundException ex = ResourceNotFoundException.of("user %d", 42);
        assertThat(ex.getMessage()).isEqualTo("user 42");
        ResourceNotFoundException plain = new ResourceNotFoundException("plain");
        assertThat(plain.getMessage()).isEqualTo("plain");
    }

    @Test
    void globalExceptionHandler_handlesConstraintAndGeneric() {
        GlobalExceptionHandler h = new GlobalExceptionHandler();
        var cve = h.handleConstraint(new ConstraintViolationException("bad", java.util.Set.of()));
        assertThat(cve.getStatusCode().value()).isEqualTo(400);

        var gen = h.handleGeneric(new RuntimeException("oops"));
        assertThat(gen.getStatusCode().value()).isEqualTo(500);

        var nf = h.handleNotFound(new ResourceNotFoundException("nope"));
        assertThat(nf.getStatusCode().value()).isEqualTo(404);
    }
}
