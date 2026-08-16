package com.financejobwatcher.domain.port;

import com.financejobwatcher.collector.CollectorResult;
import com.financejobwatcher.domain.model.Source;

public interface JobCollector {
    Source source();

    CollectorResult collect();
}

