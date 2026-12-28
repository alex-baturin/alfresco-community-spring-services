package pro.abgrid.alfresco.example;

import tools.jackson.databind.JsonNode;
import pro.abgrid.alfresco.dto.core.Node;
import pro.abgrid.alfresco.dto.core.NodeEntry;
import pro.abgrid.alfresco.model.StreamingUploadRequest;
import pro.abgrid.alfresco.model.search.SearchResultPage;
import pro.abgrid.alfresco.service.AlfrescoClient;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alfresco")
public class AlfrescoExampleController {

    private final AlfrescoClient alfresco;

    public AlfrescoExampleController(AlfrescoClient alfresco) {
        this.alfresco = alfresco;
    }

    @PostMapping(value = "/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UploadedDocument upload(
            @RequestParam String parentId,
            @RequestPart("file") MultipartFile file,
            @RequestParam(defaultValue = "true") boolean autoRename,
            @RequestParam(defaultValue = "false") boolean deepIndex,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String description) throws IOException {

        StreamingUploadRequest request = new StreamingUploadRequest(
                parentId,
                file.getOriginalFilename(),
                file.getResource(),
                "cm:content",
                List.of("cm:titled"),
                uploadProperties(title, description),
                autoRename,
                true,
                true
        );

        NodeEntry created = alfresco.content().upload(request, deepIndex);
        Node node = created.getEntry();

        return new UploadedDocument(
                node.getId(),
                node.getName(),
                node.getNodeType(),
                node.getParentId()
        );
    }

    @GetMapping("/documents/{nodeId}")
    public Node node(@PathVariable String nodeId) {
        return alfresco.content().get(nodeId).getEntry();
    }

    @GetMapping("/documents/{nodeId}/metadata")
    public Map<String, Object> metadata(@PathVariable String nodeId) {
        return alfresco.metadata().properties(nodeId);
    }

    @GetMapping("/documents/{nodeId}/content")
    public ResponseEntity<StreamingResponseBody> download(@PathVariable String nodeId) {
        Node node = alfresco.content().get(nodeId).getEntry();
        String mimeType = node != null && node.getContent() != null
                ? node.getContent().getMimeType()
                : MediaType.APPLICATION_OCTET_STREAM_VALUE;
        String filename = node != null && node.getName() != null ? node.getName() : nodeId;

        StreamingResponseBody body = output -> alfresco.content().downloadTo(nodeId, output);
        return ResponseEntity.ok()
                .contentType(safeMediaType(mimeType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(filename, StandardCharsets.UTF_8)
                                .build()
                                .toString())
                .body(body);
    }

    /** Lists namespace prefixes registered in ACS 26.3+. */
    @GetMapping("/namespaces")
    public JsonNode namespaces() {
        return alfresco.namespaces().listRaw();
    }

    /** Returns the namespace URI to prefix map without the Alfresco REST envelope. */
    @GetMapping("/namespaces/map")
    public Map<String, String> namespaceMap() {
        return alfresco.namespaces().getPrefixUriMap();
    }

    /** Resolves a registered prefix to its namespace URI. */
    @GetMapping("/namespaces/uri")
    public ResponseEntity<String> namespaceUri(@RequestParam String prefix) {
        return alfresco.namespaces().getUriByPrefix(prefix)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public SearchResultPage search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return alfresco.search().userQueryTyped(q, page, size);
    }

    private static Map<String, Object> uploadProperties(String title, String description) {
        Map<String, Object> properties = new java.util.LinkedHashMap<>();
        if (title != null && !title.isBlank()) {
            properties.put("cm:title", title);
        }
        if (description != null && !description.isBlank()) {
            properties.put("cm:description", description);
        }
        return properties.isEmpty() ? null : properties;
    }

    private static MediaType safeMediaType(String value) {
        if (value == null || value.isBlank()) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
        try {
            return MediaType.parseMediaType(value);
        } catch (IllegalArgumentException ignored) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }

    public record UploadedDocument(String id, String name, String nodeType, String parentId) {
    }
}
