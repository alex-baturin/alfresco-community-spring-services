package pro.abgrid.alfresco.service.metadata;

import org.springframework.stereotype.Service;
import pro.abgrid.alfresco.api.NamespacePrefixesApi;
import tools.jackson.databind.JsonNode;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * RU: Высокоуровневый доступ к пространствам имён моделей Alfresco (ACS 26.3+).
 * EN: High-level access to Alfresco model namespaces (ACS 26.3+).
 */
@Service
public class AlfrescoNamespaceService {
    private final NamespacePrefixesApi api;

    /**
     * RU: Создаёт сервис доступа к реестру пространств имён.
     * EN: Creates a namespace registry service.
     *
     * @param api RU: REST API пространств имён. EN: namespace registry REST API.
     */
    public AlfrescoNamespaceService(NamespacePrefixesApi api) {
        this.api = api;
    }

    /**
     * RU: Возвращает исходный JSON со списком зарегистрированных префиксов.
     * EN: Returns the original JSON containing registered namespace prefixes.
     *
     * @return RU: JSON-ответ Alfresco. EN: unmodified Alfresco JSON response.
     */
    public JsonNode listRaw() {
        return api.getNamespacePrefixes();
    }

    /**
     * RU: Возвращает карту URI пространства имён -&gt; префикс без REST-обёртки.
     * EN: Returns a namespace URI -&gt; prefix map without the REST envelope.
     *
     * <p>RU: Ожидает формат ACS 26.3: list.entries[].entry.prefixUriMap.
     * Невалидный ответ вызывает IllegalStateException, а не превращается в пустой реестр.
     * EN: Expects the verified ACS 26.3 response shape. An invalid response fails fast.</p>
     *
     * @return RU: неизменяемая карта URI -&gt; префикс. EN: unmodifiable URI -&gt; prefix map.
     */
    public Map<String, String> getPrefixUriMap() {
        JsonNode response = listRaw();
        JsonNode entries = response == null ? null : response.path("list").path("entries");
        if (entries == null || !entries.isArray()) {
            throw new IllegalStateException("Unexpected Alfresco namespace response: list.entries is not an array");
        }
        Map<String, String> result = new LinkedHashMap<>();
        for (JsonNode wrapper : entries) {
            JsonNode mapping = wrapper.path("entry").path("prefixUriMap");
            if (!mapping.isObject()) {
                throw new IllegalStateException("Unexpected Alfresco namespace response: entry.prefixUriMap is not an object");
            }
            for (Map.Entry<String, JsonNode> item : mapping.properties()) {
                if (!item.getValue().isTextual()) {
                    throw new IllegalStateException("Unexpected Alfresco namespace response: prefix must be a string");
                }
                result.put(item.getKey(), item.getValue().asText());
            }
        }
        return Collections.unmodifiableMap(result);
    }

    /**
     * RU: Находит URI пространства имён по его префиксу (например, cm).
     * EN: Looks up a namespace URI by prefix (for example, cm).
     *
     * @param prefix RU: искомый префикс. EN: namespace prefix to find.
     * @return RU: URI или Optional.empty(), если префикс отсутствует.
     *         EN: URI, or Optional.empty() when the prefix is not registered.
     */
    public Optional<String> getUriByPrefix(String prefix) {
        if (prefix == null || prefix.isBlank()) {
            throw new IllegalArgumentException("prefix must not be blank");
        }
        return getPrefixUriMap().entrySet().stream()
                .filter(entry -> prefix.equals(entry.getValue()))
                .map(Map.Entry::getKey)
                .findFirst();
    }
}
