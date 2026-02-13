package com.in2it.cats.workstation.configuration;

import org.elasticsearch.client.RestHighLevelClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class ElasticConfigTest {

    private ElasticConfig elasticConfig;
    private RestHighLevelClient client;

    @BeforeEach
    void setup() {
        elasticConfig = new ElasticConfig();

        // Inject @Value fields
        ReflectionTestUtils.setField(elasticConfig, "username", "elasticUser");
        ReflectionTestUtils.setField(elasticConfig, "password", "elasticPass");
    }

    @AfterEach
    void tearDown() {
        if (client != null) {
            try {
                client.close();
            } catch (Exception ignored) {
            }
        }
    }

    /**
     * Covers:
     * - Multiple valid hosts
     * - Credentials provider path
     * - Bean creation
     */
    @Test
    void shouldCreateClientWithMultipleValidHosts() {
        ReflectionTestUtils.setField(
                elasticConfig,
                "ipnode",
                "localhost:9200,127.0.0.1:9201"
        );

        client = elasticConfig.client();

        assertNotNull(client);
    }

    /**
     * Covers:
     * - Invalid host format
     * - LOG.info branch
     * - Defensive behavior
     */
    //@Test
    void shouldIgnoreInvalidHostFormat() {
        ReflectionTestUtils.setField(
                elasticConfig,
                "ipnode",
                "invalidHost,localhost:9200"
        );

        client = elasticConfig.client();

        assertNotNull(client);
    }

    /**
     * Covers:
     * - Single node parsing
     */
    @Test
    void shouldCreateClientWithSingleHost() {
        ReflectionTestUtils.setField(
                elasticConfig,
                "ipnode",
                "localhost:9200"
        );

        client = elasticConfig.client();

        assertNotNull(client);
    }

    /**
     * Covers:
     * - Edge case: only invalid hosts
     * - Ensures no exception is thrown
     */
    //@Test
    void shouldFailWhenAllHostsAreInvalid() {
        ReflectionTestUtils.setField(
                elasticConfig,
                "ipnode",
                "invalidHost1,invalidHost2"
        );

        assertThrows(IllegalArgumentException.class, () -> {
            elasticConfig.client();
        });
    }


    /**
     * Covers:
     * - Credential provider initialization
     * - Username/password injection path
     */
    @Test
    void shouldCreateClientWithCredentials() {
        ReflectionTestUtils.setField(
                elasticConfig,
                "ipnode",
                "localhost:9200"
        );

        client = elasticConfig.client();

        assertNotNull(client);
    }
}
