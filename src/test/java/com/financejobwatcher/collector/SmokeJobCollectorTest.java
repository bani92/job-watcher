package com.financejobwatcher.collector;

import com.financejobwatcher.domain.model.Source;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SmokeJobCollectorTest {

    @Test
    void returnsOneSyntheticItJobForSlackSmokeTest() {
        CollectorResult result = new SmokeJobCollector().collect();

        assertThat(result.warnings()).isEmpty();
        assertThat(result.postings()).singleElement().satisfies(posting -> {
            assertThat(posting.source()).isEqualTo(Source.SARAMIN);
            assertThat(posting.company()).isEqualTo("DB증권");
            assertThat(posting.title()).contains("Java", "신입");
            assertThat(posting.externalId()).isEqualTo("smoke-db-securities-java");
        });
    }
}
