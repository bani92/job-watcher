package com.financejobwatcher.collector;

import com.financejobwatcher.domain.model.Source;
import com.financejobwatcher.domain.port.JobCollector;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public final class SaraminJobCollector implements JobCollector {

    private final SaraminClient client;
    private final SaraminResponseParser parser;
    private final List<String> targetCompanyKeywords;

    public SaraminJobCollector(SaraminClient client, SaraminResponseParser parser,
                               List<String> targetCompanyKeywords) {
        this.client = client;
        this.parser = parser;
        this.targetCompanyKeywords = List.copyOf(targetCompanyKeywords);
    }

    @Override
    public Source source() {
        return Source.SARAMIN;
    }

    @Override
    public CollectorResult collect() {
        List<com.financejobwatcher.domain.model.JobPosting> postings = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        Instant collectedAt = Instant.now();
        for (String companyKeyword : targetCompanyKeywords) {
            try {
                SaraminResponseParser.ParseResult result = parser.parse(client.search(companyKeyword), collectedAt);
                postings.addAll(result.postings());
                warnings.addAll(result.warnings());
            } catch (RuntimeException exception) {
                throw new CollectorException("Saramin search failed for " + companyKeyword, exception);
            }
        }
        return new CollectorResult(postings, warnings);
    }
}

