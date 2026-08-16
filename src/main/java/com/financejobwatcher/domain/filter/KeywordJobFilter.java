package com.financejobwatcher.domain.filter;

import com.financejobwatcher.domain.model.JobPosting;

import java.util.List;
import java.util.Locale;

import com.financejobwatcher.domain.port.JobFilter;

public final class KeywordJobFilter implements JobFilter {

    private static final List<String> DEFAULT_IT_KEYWORDS = List.of(
            "it", "ict", "개발", "전산", "digital", "디지털", "java", "backend", "백엔드", "정보기술"
    );
    private static final List<String> ACCEPTED_CAREER_TYPES = List.of("신입", "인턴", "신입/경력", "신입 및 경력");

    private final List<String> itKeywords;

    public KeywordJobFilter(List<String> itKeywords) {
        this.itKeywords = itKeywords.stream()
                .map(value -> value.toLowerCase(Locale.ROOT))
                .toList();
    }

    public static KeywordJobFilter defaultFilter() {
        return new KeywordJobFilter(DEFAULT_IT_KEYWORDS);
    }

    @Override
    public boolean matches(JobPosting posting) {
        String career = normalize(posting.careerType());
        boolean acceptedCareer = ACCEPTED_CAREER_TYPES.stream().anyMatch(career::contains);
        boolean experiencedOnly = career.contains("경력직") || career.equals("경력") || career.startsWith("경력 ");
        if (!acceptedCareer || experiencedOnly) {
            return false;
        }

        String searchableText = posting.searchableText().toLowerCase(Locale.ROOT);
        return itKeywords.stream().anyMatch(searchableText::contains);
    }

    private static String normalize(String value) {
        return value == null ? "" : value
                .replace("·", "/")
                .replace("ㆍ", "/")
                .replace("및", "/")
                .replaceAll("\\s+", "")
                .toLowerCase(Locale.ROOT);
    }
}
