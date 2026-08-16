package com.financejobwatcher.collector;

import com.financejobwatcher.domain.model.JobPosting;
import com.financejobwatcher.domain.model.Source;
import com.financejobwatcher.domain.port.JobCollector;

import java.time.Instant;
import java.util.List;

/** A deterministic collector used to verify Slack and seen-state wiring without an API key. */
public final class SmokeJobCollector implements JobCollector {

    @Override
    public Source source() {
        return Source.SARAMIN;
    }

    @Override
    public CollectorResult collect() {
        JobPosting posting = new JobPosting(
                Source.SARAMIN,
                "DB증권",
                "[SMOKE] Java 신입 개발자",
                "IT개발",
                "정규직",
                "신입",
                "Slack Webhook 연동 확인용 테스트 공고입니다.",
                List.of("IT", "Java", "개발"),
                null,
                "https://example.com/finance-job-watcher/smoke",
                "smoke-db-securities-java",
                Instant.now()
        );
        return new CollectorResult(List.of(posting), List.of());
    }
}
