package pro.abgrid.alfresco.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import pro.abgrid.alfresco.service.metadata.AlfrescoNamespaceService;
import tools.jackson.databind.JsonNode;

import static org.assertj.core.api.Assertions.assertThat;

/** Integration verification of the namespace endpoint introduced in Alfresco 26.3. */
@SpringBootTest(classes = AlfrescoNamespace26_3IntegrationTest.TestApp.class)
class AlfrescoNamespace26_3IntegrationTest extends AlfrescoIntegrationTestBase {

    @Autowired AlfrescoNamespaceService namespaces;

    @Test
    void namespacePrefixEndpointReturnsRegisteredNamespaces() {
        // Call the live endpoint via the public high-level service, not a mock.
        JsonNode response = namespaces.listRaw();
        assertThat(response).as("GET /namespace-prefix response").isNotNull();
        assertThat(response.isObject() || response.isArray())
                .as("Expected a JSON object or array of namespace mappings: %s", response)
                .isTrue();
        assertThat(response.isEmpty())
                .as("Alfresco should register built-in namespaces: %s", response)
                .isFalse();
        // Verified against the real ACS 26.3 shape: list.entries[].entry.prefixUriMap.
        assertThat(namespaces.getPrefixUriMap())
                .containsEntry("http://www.alfresco.org/model/content/1.0", "cm");
        assertThat(namespaces.getUriByPrefix("cm"))
                .contains("http://www.alfresco.org/model/content/1.0");
        System.out.println("[ACS 26.3] Namespace prefixes (live response): " + response);
    }

    @SpringBootApplication
    @ComponentScan(basePackages = "pro.abgrid.alfresco")
    static class TestApp {}
}
