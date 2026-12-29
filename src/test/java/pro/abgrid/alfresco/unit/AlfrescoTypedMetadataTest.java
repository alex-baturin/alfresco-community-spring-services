package pro.abgrid.alfresco.unit;

import org.junit.jupiter.api.Test;
import pro.abgrid.alfresco.api.NodesApi;
import pro.abgrid.alfresco.dto.core.NodeBodyUpdate;
import pro.abgrid.alfresco.dto.core.NodeEntry;
import pro.abgrid.alfresco.service.metadata.AlfrescoMetadataService;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AlfrescoTypedMetadataTest {
    private final NodesApi api = mock(NodesApi.class);
    private final AlfrescoMetadataService metadata = new AlfrescoMetadataService(api);

    @Test
    void preservesTypedPropertiesInSingleUpdate() {
        Map<String, Object> properties = Map.of(
                "ecorp:recipientIds", List.of("user-1", "user-2"),
                "ecorp:received", true,
                "ecorp:deliveryCount", 3
        );
        NodeBodyUpdate body = new NodeBodyUpdate();
        body.setProperties(properties);
        assertThat(body.getProperties()).containsEntry("ecorp:recipientIds", List.of("user-1", "user-2"))
                .containsEntry("ecorp:received", true)
                .containsEntry("ecorp:deliveryCount", 3);
    }

    @Test
    void rejectsEmptyCombinedMetadataUpdate() {
        assertThatThrownBy(() -> metadata.updateMetadata("id", null, null))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(api);
    }

    @Test
    void combinedUpdateDoesNotRequirePriorReadAndDeduplicatesAspects() {
        when(api.updateNode(eq("id"), anyList(), isNull(), any(NodeBodyUpdate.class)))
                .thenReturn(new NodeEntry());
        metadata.updateMetadata("id", List.of("cm:titled", "cm:titled"),
                Map.of("ecorp:recipientIds", List.of("user-1")));
        var capture = org.mockito.ArgumentCaptor.forClass(NodeBodyUpdate.class);
        verify(api).updateNode(eq("id"), anyList(), isNull(), capture.capture());
        assertThat(capture.getValue().getAspectNames()).containsExactly("cm:titled");
        assertThat(capture.getValue().getProperties()).containsEntry("ecorp:recipientIds", List.of("user-1"));
        verifyNoMoreInteractions(api);
    }
}
