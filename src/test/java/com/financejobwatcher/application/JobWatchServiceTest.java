package com.financejobwatcher.application;

import com.financejobwatcher.collector.CollectorException;
import com.financejobwatcher.collector.CollectorResult;
import com.financejobwatcher.domain.model.JobIdentity;
import com.financejobwatcher.domain.model.JobPosting;
import com.financejobwatcher.domain.model.Source;
import com.financejobwatcher.domain.port.JobCollector;
import com.financejobwatcher.domain.port.JobFilter;
import com.financejobwatcher.domain.port.JobNotifier;
import com.financejobwatcher.domain.port.SeenJobStore;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JobWatchServiceTest {

    @Test
    void notifiesOnlyNewMatchingJobsAndMarksSeenAfterNotification() {
        JobPosting newJob = posting("1001", "DB증권", "Java 신입 개발자");
        JobPosting seenJob = posting("1002", "신한투자증권", "Backend 인턴");
        RecordingNotifier notifier = new RecordingNotifier();
        MemorySeenStore seenStore = new MemorySeenStore(List.of(seenJob.identity()));

        JobWatchResult result = service(List.of(new FixedCollector(newJob, seenJob)), seenStore, notifier).run();

        assertThat(result.notifiedCount()).isEqualTo(1);
        assertThat(notifier.postings).containsExactly(newJob);
        assertThat(seenStore.marked).containsExactly(newJob.identity());
        assertThat(result.isSuccessful()).isTrue();
    }

    @Test
    void continuesWhenOneCollectorFailsAndReturnsFailureStatus() {
        JobPosting goodJob = posting("2001", "DB증권", "Java 신입 개발자");
        RecordingNotifier notifier = new RecordingNotifier();

        JobWatchResult result = service(List.of(
                new FailingCollector(),
                new FixedCollector(goodJob)
        ), new MemorySeenStore(List.of()), notifier).run();

        assertThat(result.notifiedCount()).isEqualTo(1);
        assertThat(notifier.postings).containsExactly(goodJob);
        assertThat(result.isSuccessful()).isFalse();
        assertThat(result.errors()).hasSize(1);
    }

    @Test
    void doesNotMarkSeenWhenNotifierFails() {
        JobPosting job = posting("3001", "DB증권", "Java 신입 개발자");
        MemorySeenStore seenStore = new MemorySeenStore(List.of());
        JobNotifier failingNotifier = posting -> { throw new RuntimeException("Slack down"); };

        JobWatchResult result = service(List.of(new FixedCollector(job)), seenStore, failingNotifier).run();

        assertThat(result.notifiedCount()).isZero();
        assertThat(seenStore.marked).isEmpty();
        assertThat(result.isSuccessful()).isFalse();
    }

    private JobWatchService service(List<JobCollector> collectors, SeenJobStore seenStore, JobNotifier notifier) {
        return new JobWatchService(
                collectors,
                List.of(posting -> posting.company().contains("증권"), posting -> posting.title().contains("Java")),
                seenStore,
                notifier
        );
    }

    private JobPosting posting(String id, String company, String title) {
        return new JobPosting(Source.SARAMIN, company, title, "IT개발", "정규직", "신입",
                null, List.of("Java"), null, "https://example.com/jobs/" + id, id, Instant.now());
    }

    private record FixedCollector(JobPosting... postings) implements JobCollector {
        @Override
        public Source source() {
            return Source.SARAMIN;
        }

        @Override
        public CollectorResult collect() {
            return new CollectorResult(List.of(postings), List.of());
        }
    }

    private static final class FailingCollector implements JobCollector {
        @Override
        public Source source() {
            return Source.SARAMIN;
        }

        @Override
        public CollectorResult collect() {
            throw new CollectorException("source unavailable");
        }
    }

    private static final class MemorySeenStore implements SeenJobStore {
        private final List<JobIdentity> existing;
        private final List<JobIdentity> marked = new ArrayList<>();

        private MemorySeenStore(List<JobIdentity> existing) {
            this.existing = new ArrayList<>(existing);
        }

        @Override
        public boolean contains(JobIdentity identity) {
            return existing.contains(identity) || marked.contains(identity);
        }

        @Override
        public void markSeen(JobIdentity identity) {
            marked.add(identity);
        }
    }

    private static final class RecordingNotifier implements JobNotifier {
        private final List<JobPosting> postings = new ArrayList<>();

        @Override
        public void notify(JobPosting posting) {
            postings.add(posting);
        }
    }
}
