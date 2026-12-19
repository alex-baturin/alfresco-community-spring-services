package pro.abgrid.alfresco.service.metadata;

import org.springframework.stereotype.Service;
import pro.abgrid.alfresco.api.NamespacePrefixesApi;
import tools.jackson.databind.JsonNode;

/** Fetches the registered content model namespaces from Alfresco Community 26.3+. */
@Service
public class AlfrescoNamespaceService {
    private final NamespacePrefixesApi api;

    public AlfrescoNamespaceService(NamespacePrefixesApi api) { this.api = api; }

    /** Returns the original JSON until the response schema is verified against a live 26.3 repository. */
    public JsonNode listRaw() { return api.getNamespacePrefixes(); }
}
