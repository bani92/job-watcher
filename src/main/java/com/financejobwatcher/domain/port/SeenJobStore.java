package com.financejobwatcher.domain.port;

import com.financejobwatcher.domain.model.JobIdentity;

public interface SeenJobStore {
    boolean contains(JobIdentity identity);

    void markSeen(JobIdentity identity);
}

