package com.financejobwatcher.domain.filter;

import com.financejobwatcher.domain.model.JobPosting;
import com.financejobwatcher.domain.port.JobFilter;

import java.util.List;
import java.util.Locale;

public final class TargetCompanyFilter implements JobFilter {

    private static final List<String> DEFAULT_TARGETS = List.of("DB증권", "신한투자증권");
    private final List<String> targetCompanyNames;

    public TargetCompanyFilter(List<String> targetCompanyNames) {
        this.targetCompanyNames = targetCompanyNames.stream()
                .map(TargetCompanyFilter::normalize)
                .toList();
    }

    public static TargetCompanyFilter defaultFilter() {
        return new TargetCompanyFilter(DEFAULT_TARGETS);
    }

    @Override
    public boolean matches(JobPosting posting) {
        String company = normalize(posting.company());
        return targetCompanyNames.stream().anyMatch(company::contains);
    }

    private static String normalize(String value) {
        return value == null ? "" : value
                .replace("(주)", "")
                .replace("㈜", "")
                .replaceAll("\\s+", "")
                .toLowerCase(Locale.ROOT);
    }
}

