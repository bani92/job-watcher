package com.financejobwatcher.notification;

import com.financejobwatcher.domain.model.JobPosting;
import com.financejobwatcher.domain.model.Source;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SlackMessageFormatterTest {

    @Test
    void formatsOnePostingAsReadableMultilineMessage() {
        JobPosting posting = new JobPosting(
                Source.SARAMIN,
                "DB증권",
                "2026년 ICT 신입 채용",
                "IT",
                "정규직",
                "신입",
                null,
                List.of("Java", "Spring"),
                LocalDateTime.of(2026, 8, 18, 17, 0),
                "https://example.com/jobs/123",
                "123",
                Instant.parse("2026-08-16T00:00:00Z")
        );

        String message = SlackMessageFormatter.format(posting);

        assertThat(message)
                .contains("🚨 새로운 금융 IT 채용공고")
                .contains("DB증권")
                .contains("2026년 ICT 신입 채용")
                .contains("직무: IT")
                .contains("구분: 신입 / 정규직")
                .contains("마감: 2026.08.18 17:00")
                .contains("키워드: Java / Spring")
                .contains("공고보기: https://example.com/jobs/123")
                .doesNotContain("null");
    }

    @Test
    void formatsMissingOptionalValuesWithoutLiteralNull() {
        JobPosting posting = new JobPosting(
                Source.SARAMIN,
                "신한투자증권",
                "대학생 체험형 인턴",
                null,
                null,
                "인턴",
                null,
                List.of(),
                null,
                "https://example.com/jobs/456",
                null,
                Instant.now()
        );

        String message = SlackMessageFormatter.format(posting);

        assertThat(message).contains("직무: 미정").contains("마감: 미정").contains("키워드: 미정");
        assertThat(message).doesNotContain("null");
    }
}
