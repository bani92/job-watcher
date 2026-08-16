package com.financejobwatcher.domain.filter;

import com.financejobwatcher.domain.model.JobPosting;
import com.financejobwatcher.domain.model.Source;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class KeywordJobFilterTest {

    private final KeywordJobFilter filter = KeywordJobFilter.defaultFilter();

    @Test
    void acceptsNewGradItPostingByTitleAndCareerType() {
        JobPosting posting = posting("Java Backend 개발자", "IT", "신입");

        assertThat(filter.matches(posting)).isTrue();
    }

    @Test
    void acceptsInternPostingWhenItKeywordIsInDescription() {
        JobPosting posting = new JobPosting(
                Source.SARAMIN,
                "신한투자증권",
                "대학생 체험형 인턴",
                "기타",
                "인턴",
                "인턴",
                "AI 솔루션부의 백엔드 개발 및 Java 기반 업무",
                List.of("Java"),
                null,
                "https://example.com/jobs/1",
                "1",
                Instant.now()
        );

        assertThat(filter.matches(posting)).isTrue();
    }

    @Test
    void acceptsSaraminMiddleDotNotationForNewGradOrExperienced() {
        assertThat(filter.matches(posting("Java Backend Developer", "IT", "신입·경력"))).isTrue();
    }

    @Test
    void rejectsNonItCareerOnlyPosting() {
        JobPosting posting = posting("재무회계 담당자", "재무", "경력");

        assertThat(filter.matches(posting)).isFalse();
    }

    @Test
    void rejectsItPostingThatIsOnlyForExperiencedCandidates() {
        JobPosting posting = posting("Backend Engineer", "IT", "경력직");

        assertThat(filter.matches(posting)).isFalse();
    }

    private JobPosting posting(String title, String category, String careerType) {
        return new JobPosting(
                Source.SARAMIN,
                "DB증권",
                title,
                category,
                "정규직",
                careerType,
                null,
                List.of(),
                null,
                "https://example.com/jobs/1",
                "1",
                Instant.now()
        );
    }
}
