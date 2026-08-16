package com.financejobwatcher.collector;

import com.financejobwatcher.domain.model.JobPosting;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SaraminResponseParserTest {

    @Test
    void parsesActiveJobsAndMapsNestedSaraminFields() throws IOException {
        SaraminResponseParser parser = new SaraminResponseParser();

        SaraminResponseParser.ParseResult result = parser.parse(fixture(), Instant.parse("2026-08-16T00:00:00Z"));

        assertThat(result.warnings()).isEmpty();
        assertThat(result.postings()).hasSize(2);
        JobPosting db = result.postings().getFirst();
        assertThat(db.company()).isEqualTo("DB증권(주)");
        assertThat(db.title()).isEqualTo("ICT본부 백엔드 개발자 채용");
        assertThat(db.jobCategory()).isEqualTo("IT개발·데이터");
        assertThat(db.employmentType()).isEqualTo("정규직");
        assertThat(db.careerType()).isEqualTo("신입·경력");
        assertThat(db.externalId()).isEqualTo("1001");
        assertThat(db.keywords()).containsExactly("Java", "Spring", "SQL");
        assertThat(db.deadline()).hasToString("2026-08-18T17:00");
    }

    @Test
    void returnsEmptyResultWhenApiHasNoJobs() {
        SaraminResponseParser.ParseResult result = new SaraminResponseParser()
                .parse("{\"jobs\":{\"count\":0,\"job\":[]}}", Instant.now());

        assertThat(result.postings()).isEmpty();
        assertThat(result.warnings()).isEmpty();
    }

    @Test
    void skipsMalformedJobAndKeepsValidJobsWithWarning() {
        String response = """
                {"jobs":{"job":[
                  {"id":"broken","active":1,"url":"https://example.com/broken","company":{"detail":{"name":"DB증권"}},"position":{}},
                  {"id":"valid","active":1,"url":"https://example.com/valid","company":{"detail":{"name":"DB증권"}},"position":{"title":"Java 신입","experience-level":{"name":"신입"}}}
                ]}}
                """;

        SaraminResponseParser.ParseResult result = new SaraminResponseParser().parse(response, Instant.now());

        assertThat(result.postings()).hasSize(1);
        assertThat(result.postings().getFirst().externalId()).isEqualTo("valid");
        assertThat(result.warnings()).singleElement().asString().contains("position.title is missing");
    }

    private String fixture() throws IOException {
        try (InputStream input = getClass().getResourceAsStream("/saramin/job-search.json")) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
