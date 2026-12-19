package pro.abgrid.alfresco.api;

import org.springframework.web.service.annotation.GetExchange;
import tools.jackson.databind.JsonNode;

/** Alfresco Community 26.3+ namespace prefix registry REST API. */
public interface NamespacePrefixesApi {
    /** Returns the server response unmodified; no undocumented shape assumptions. */
    @GetExchange("/namespace-prefix")
    JsonNode getNamespacePrefixes();
}
