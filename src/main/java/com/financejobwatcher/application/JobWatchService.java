package com.financejobwatcher.application;

import com.financejobwatcher.collector.CollectorResult;
import com.financejobwatcher.domain.model.JobPosting;
import com.financejobwatcher.domain.port.JobCollector;
import com.financejobwatcher.domain.port.JobFilter;
import com.financejobwatcher.domain.port.JobNotifier;
import com.financejobwatcher.domain.port.SeenJobStore;

import java.util.ArrayList;
import java.util.List;

public final class JobWatchService {

    private final List<JobCollector> collectors;
    private final List<JobFilter> filters;
    private final SeenJobStore seenJobStore;
    private final JobNotifier notifier;

    public JobWatchService(List<JobCollector> collectors, List<JobFilter> filters,
                           SeenJobStore seenJobStore, JobNotifier notifier) {
        this.collectors = List.copyOf(collectors);
        this.filters = List.copyOf(filters);
        this.seenJobStore = seenJobStore;
        this.notifier = notifier;
    }

    public JobWatchResult run() {
        List<String> warnings = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        int notifiedCount = 0;

        for (JobCollector collector : collectors) {
            CollectorResult result;
            try {
                result = collector.collect();
            } catch (RuntimeException exception) {
                errors.add(collector.source().displayName() + " 수집 실패: " + message(exception));
                continue;
            }
            warnings.addAll(result.warnings());
            for (JobPosting posting : result.postings()) {
                if (!matchesAll(posting)) {
                    continue;
                }
                if (isSeen(posting, errors)) {
                    continue;
                }
                try {
                    notifier.notify(posting);
                    seenJobStore.markSeen(posting.identity());
                    notifiedCount++;
                } catch (RuntimeException exception) {
                    errors.add("알림 또는 seen 저장 실패(" + posting.identity().key() + "): " + message(exception));
                }
            }
        }

        return new JobWatchResult(notifiedCount, warnings, errors);
    }

    private boolean matchesAll(JobPosting posting) {
        return filters.stream().allMatch(filter -> filter.matches(posting));
    }

    private boolean isSeen(JobPosting posting, List<String> errors) {
        try {
            return seenJobStore.contains(posting.identity());
        } catch (RuntimeException exception) {
            errors.add("seen 조회 실패(" + posting.identity().key() + "): " + message(exception));
            return true;
        }
    }

    private static String message(RuntimeException exception) {
        return exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage();
    }
}

