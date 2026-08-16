package com.financejobwatcher.domain.filter;

import com.financejobwatcher.domain.model.JobPosting;
import com.financejobwatcher.domain.model.Source;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TargetCompanyFilterTest {

    private final TargetCompanyFilter filter = TargetCompanyFilter.defaultFilter();

    @Test
    void acceptsTargetCompanyNameWithCorporateSuffix() {
        assertThat(filter.matches(posting("DB증권(주)"))).isTrue();
    }

    @Test
    void rejectsOtherFinancialCompany() {
        assertThat(filter.matches(posting("한국투자증권"))).isFalse();
    }

    private JobPosting posting(String company) {
        return new JobPosting(
                Source.SARAMIN,
                company,
                "ICT 신입 개발자",
                "IT",
                "정규직",
                "신입",
                null,
                List.of(),
                null,
                "https://example.com/jobs/1",
                "1",
                Instant.now()
        );
    }
}

