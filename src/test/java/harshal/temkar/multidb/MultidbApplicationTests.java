package harshal.temkar.multidb;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Smoke test that boots the full Spring context against the H2-backed test
 * configuration. Ensures both data-sources, JPA stacks, and Feign clients
 * wire up cleanly.
 */
@SpringBootTest
@TestPropertySource(properties = {
        "app.integration.profile-base-url=http://localhost",
        "app.integration.document-base-url=http://localhost"
})
class MultidbApplicationTests {

    @Test
    void contextLoads() {
        // verifies that all beans (2 datasources, 2 EMFs, 2 TXs, mappers,
        // services, controllers and Feign clients) are wired correctly.
    }

}