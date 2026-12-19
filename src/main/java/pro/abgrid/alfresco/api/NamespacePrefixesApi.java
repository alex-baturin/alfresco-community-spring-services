package pro.abgrid.alfresco.api;

import org.springframework.web.service.annotation.GetExchange;
import tools.jackson.databind.JsonNode;

/** Alfresco Community 26.3+ namespace prefix registry REST API. */
public interface NamespacePrefixesApi {
    /**
     * RU: Получает реестр префиксов непосредственно от сервера.
     * EN: Fetches the namespace prefix registry directly from the server.
     *
     * @return RU: исходный JSON-ответ сервера. EN: unmodified server JSON response.
     */
    @GetExchange("/namespace-prefix")
    JsonNode getNamespacePrefixes();
}
