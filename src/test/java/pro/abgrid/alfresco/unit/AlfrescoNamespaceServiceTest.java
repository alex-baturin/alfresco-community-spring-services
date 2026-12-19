package pro.abgrid.alfresco.unit;

import org.junit.jupiter.api.Test;
import pro.abgrid.alfresco.api.NamespacePrefixesApi;
import pro.abgrid.alfresco.service.metadata.AlfrescoNamespaceService;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AlfrescoNamespaceServiceTest {
    private final JsonMapper mapper = new JsonMapper();
    private final NamespacePrefixesApi api = mock(NamespacePrefixesApi.class);
    private final AlfrescoNamespaceService service = new AlfrescoNamespaceService(api);

    @Test
    void unwrapsVerifiedAlfrescoShapeAndResolvesPrefix() throws Exception {
        when(api.getNamespacePrefixes()).thenReturn(mapper.readTree("""
                {"list":{"pagination":{"count":1},"entries":[{"entry":{"prefixUriMap":{
                "http://www.alfresco.org/model/content/1.0":"cm",
                "http://www.alfresco.org/model/system/1.0":"sys"}}}]}}
                """));
        assertThat(service.getPrefixUriMap()).containsEntry("http://www.alfresco.org/model/content/1.0", "cm");
        assertThat(service.getUriByPrefix("cm")).contains("http://www.alfresco.org/model/content/1.0");
        assertThat(service.getUriByPrefix("not-registered")).isEmpty();
        assertThatThrownBy(() -> service.getPrefixUriMap().put("x", "y"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void rejectsMalformedResponseInsteadOfSilentlyReturningEmptyMap() throws Exception {
        when(api.getNamespacePrefixes()).thenReturn(mapper.readTree("{\"list\":{}}"));
        assertThatThrownBy(service::getPrefixUriMap)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("list.entries");
    }

    @Test
    void rejectsMissingPrefix() {
        assertThatThrownBy(() -> service.getUriByPrefix(" "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
