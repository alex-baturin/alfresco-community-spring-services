package pro.abgrid.alfresco.unit;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import pro.abgrid.alfresco.model.StreamingUploadRequest;
import pro.abgrid.alfresco.model.UploadRequest;
import pro.abgrid.alfresco.model.ArchiveDeepIndexPolicy;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class ArchiveDeepIndexPolicyTest {
    @Test void addsAspectAndFlagWithoutLosingExistingMetadata() {
        UploadRequest original = new UploadRequest("root", "case.ZIP", new byte[]{1, 2}, "cm:content",
                List.of("cm:titled"), Map.of("cm:title", "case"), true, false, true);
        UploadRequest updated = ArchiveDeepIndexPolicy.enable(original);
        assertThat(updated.aspects()).containsExactly("cm:titled", "ecorp:deepIndexable");
        assertThat(updated.properties()).containsEntry("cm:title", "case")
                .containsEntry("ecorp:deepIndex", true);
        assertThat(updated.autoRename()).isTrue();
        assertThat(updated.versioningEnabled()).isTrue();
        assertThat(original.properties()).doesNotContainKey("ecorp:deepIndex");
    }

    @Test void avoidsDuplicateAspectAndOverwritesConflictingFlag() {
        UploadRequest original = new UploadRequest("root", "a.zip", new byte[0], "cm:content",
                List.of("ecorp:deepIndexable"), Map.of("ecorp:deepIndex", false), null, null, null);
        UploadRequest updated = ArchiveDeepIndexPolicy.enable(original);
        assertThat(updated.aspects()).containsExactly("ecorp:deepIndexable");
        assertThat(updated.properties()).containsEntry("ecorp:deepIndex", true);
    }

    @Test void supportsOtherArchiveNamesWithoutClientWhitelist() {
        for (String file : List.of("documents.tar", "archive.7z", "files.rar", "nested.tar.gz", "other.bin")) {
            UploadRequest updated = ArchiveDeepIndexPolicy.enable(new UploadRequest("root", file, new byte[]{1}));
            assertThat(updated.properties()).containsEntry("ecorp:deepIndex", true);
        }
    }

    @Test void appliesFlagToStreamingUploadWithoutReplacingResource() {
        ByteArrayResource resource = new ByteArrayResource(new byte[]{1});
        StreamingUploadRequest original = new StreamingUploadRequest("root", "archive.zip", resource);
        StreamingUploadRequest updated = ArchiveDeepIndexPolicy.enable(original);
        assertThat(updated.content()).isSameAs(resource);
        assertThat(updated.aspects()).contains("ecorp:deepIndexable");
        assertThat(updated.properties()).containsEntry("ecorp:deepIndex", true);
    }
}
