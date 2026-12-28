package pro.abgrid.alfresco.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * RU: Политика включения глубокой индексации содержимого поддерживаемых архивов.
 * EN: Opt-in archive deep indexing metadata applied atomically at node creation.
 *
 * <p>Requires the ECorp-patched Alfresco Repository with the ecorp model installed.
 * Standard Alfresco does not interpret this property for nested archive full-text indexing.
 * The library intentionally does not guess server archive support by file extension;
 * actual transformation support depends on the configured Transform Core.</p>
 */
public final class ArchiveDeepIndexPolicy {
    /** Alfresco aspect enabling ECorp deep-index metadata on a document. */
    public static final String ASPECT = "ecorp:deepIndexable";
    /** Boolean Alfresco property interpreted by the ECorp-patched repository. */
    public static final String PROPERTY = "ecorp:deepIndex";

    private ArchiveDeepIndexPolicy() { }

    /**
     * Adds deep-index metadata to an in-memory archive upload request.
     *
     * @param request original upload request, not {@code null}
     * @return a new upload request with the deep-index aspect and property
     */
    public static UploadRequest enable(UploadRequest request) {
        Objects.requireNonNull(request, "request");
        return new UploadRequest(request.parentId(), request.filename(), request.content(), request.nodeType(),
                aspects(request.aspects()), properties(request.properties()), request.autoRename(),
                request.majorVersion(), request.versioningEnabled());
    }

    /**
     * Adds deep-index metadata to a streaming archive upload request.
     *
     * @param request original streaming upload request, not {@code null}
     * @return a new streaming upload request with the deep-index aspect and property
     */
    public static StreamingUploadRequest enable(StreamingUploadRequest request) {
        Objects.requireNonNull(request, "request");
        return new StreamingUploadRequest(request.parentId(), request.filename(), request.content(), request.nodeType(),
                aspects(request.aspects()), properties(request.properties()), request.autoRename(),
                request.majorVersion(), request.versioningEnabled());
    }

    private static List<String> aspects(List<String> original) {
        List<String> result = new ArrayList<>();
        if (original != null) result.addAll(original);
        if (!result.contains(ASPECT)) result.add(ASPECT);
        return List.copyOf(result);
    }

    private static Map<String, Object> properties(Map<String, Object> original) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (original != null) result.putAll(original);
        result.put(PROPERTY, true);
        return Collections.unmodifiableMap(result);
    }
}
