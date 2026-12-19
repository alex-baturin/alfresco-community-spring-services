package pro.abgrid.alfresco.service.metadata;

import org.springframework.stereotype.Service;
import pro.abgrid.alfresco.api.NamespacePrefixesApi;
import tools.jackson.databind.JsonNode;

/** Fetches the registered content model namespaces from Alfresco Community 26.3+. */
@Service
public class AlfrescoNamespaceService {
    private final NamespacePrefixesApi api;

    /**
     * RU: Создаёт сервис доступа к реестру пространств имён.
     * EN: Creates a namespace registry service.
     *
     * @param api RU: REST API пространств имён. EN: namespace registry REST API.
     */
    public AlfrescoNamespaceService(NamespacePrefixesApi api) { this.api = api; }

    /**
     * RU: Возвращает исходный JSON со списком зарегистрированных префиксов.
     * EN: Returns the original JSON containing registered namespace prefixes.
     *
     * @return RU: JSON-ответ Alfresco. EN: unmodified Alfresco JSON response.
     */
    public JsonNode listRaw() { return api.getNamespacePrefixes(); }
}
