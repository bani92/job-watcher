package com.financejobwatcher.persistence;

import com.financejobwatcher.domain.model.JobIdentity;
import com.financejobwatcher.domain.model.Source;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JsonSeenJobStoreTest {

    @TempDir
    Path tempDir;

    @Test
    void treatsMissingFileAsEmptyStoreAndPersistsNewIdentity() {
        Path file = tempDir.resolve("seen-jobs.json");
        JobIdentity identity = new JobIdentity(Source.SARAMIN, "external:123");

        JsonSeenJobStore store = new JsonSeenJobStore(file);

        assertThat(store.contains(identity)).isFalse();
        store.markSeen(identity);

        assertThat(new JsonSeenJobStore(file).contains(identity)).isTrue();
        assertThat(Files.exists(file)).isTrue();
    }

    @Test
    void writesJsonAtomicallyWithoutLeavingTemporaryFile() throws Exception {
        Path file = tempDir.resolve("nested/seen-jobs.json");

        new JsonSeenJobStore(file).markSeen(new JobIdentity(Source.SARAMIN, "url:abc"));

        assertThat(Files.list(file.getParent()).map(Path::getFileName).map(Path::toString).toList())
                .containsExactly("seen-jobs.json");
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        Path file = tempDir.resolve("seen-jobs.json");
        Files.writeString(file, "{not-json}");

        assertThatThrownBy(() -> new JsonSeenJobStore(file).contains(
                new JobIdentity(Source.SARAMIN, "external:1")))
                .isInstanceOf(SeenJobStoreException.class);
    }
}
