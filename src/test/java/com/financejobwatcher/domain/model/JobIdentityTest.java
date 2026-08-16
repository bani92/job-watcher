package com.financejobwatcher.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JobIdentityTest {

    @Test
    void prefersExternalIdWhenAvailable() {
        JobPosting posting = new JobPosting(
                Source.SARAMIN,
                "DB증권",
                "ICT 신입 채용",
                "IT",
                "정규직",
                "신입",
                null,
                List.of(),
                null,
                "https://dbsec.example/jobs/changed-path?id=123&utm_source=mail",
                "123",
                Instant.parse("2026-08-16T00:00:00Z")
        );

        assertThat(posting.identity()).isEqualTo(new JobIdentity(Source.SARAMIN, "external:123"));
    }

    @Test
    void usesNormalizedUrlHashWhenExternalIdIsMissing() {
        JobPosting first = new JobPosting(
                Source.SARAMIN,
                "신한투자증권",
                "Backend Developer",
                "IT",
                "인턴",
                "인턴",
                null,
                List.of(),
                null,
                "https://recruit.example/jobs/42?utm_source=mail&annoId=42",
                null,
                Instant.parse("2026-08-16T00:00:00Z")
        );
        JobPosting sameJob = new JobPosting(
                Source.SARAMIN,
                "신한투자증권",
                "Backend Developer",
                "IT",
                "인턴",
                "인턴",
                null,
                List.of(),
                null,
                "https://recruit.example/jobs/42?annoId=42&utm_medium=slack",
                null,
                Instant.parse("2026-08-16T00:01:00Z")
        );

        assertThat(first.identity()).isEqualTo(sameJob.identity());
        assertThat(first.identity().key()).startsWith("url:");
    }
}
