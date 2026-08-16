package com.financejobwatcher.collector;

import com.financejobwatcher.domain.model.Source;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SaraminJobCollectorTest {

    @Test
    void searchesEachTargetCompanyAndCombinesParsedPostings() throws IOException {
        String response = fixture();
        List<String> searchedKeywords = new ArrayList<>();
        SaraminClient client = keyword -> {
            searchedKeywords.add(keyword);
            return response;
        };

        SaraminJobCollector collector = new SaraminJobCollector(client, new SaraminResponseParser(),
                List.of("DB증권", "신한투자증권"));

        CollectorResult result = collector.collect();

        assertThat(collector.source()).isEqualTo(Source.SARAMIN);
        assertThat(searchedKeywords).containsExactly("DB증권", "신한투자증권");
        assertThat(result.postings()).hasSize(4);
    }

    private String fixture() throws IOException {
        try (InputStream input = getClass().getResourceAsStream("/saramin/job-search.json")) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
