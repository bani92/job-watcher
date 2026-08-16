package com.financejobwatcher.collector;

import com.financejobwatcher.domain.model.JobPosting;

import java.util.List;

public record CollectorResult(List<JobPosting> postings, List<String> warnings) {
    public CollectorResult {
        postings = List.copyOf(postings);
        warnings = List.copyOf(warnings);
    }
}

