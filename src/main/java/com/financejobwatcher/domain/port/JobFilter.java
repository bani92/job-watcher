package com.financejobwatcher.domain.port;

import com.financejobwatcher.domain.model.JobPosting;

public interface JobFilter {
    boolean matches(JobPosting posting);
}

