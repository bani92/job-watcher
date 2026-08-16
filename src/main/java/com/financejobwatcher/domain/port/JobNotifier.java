package com.financejobwatcher.domain.port;

import com.financejobwatcher.domain.model.JobPosting;

public interface JobNotifier {
    void notify(JobPosting posting);
}

