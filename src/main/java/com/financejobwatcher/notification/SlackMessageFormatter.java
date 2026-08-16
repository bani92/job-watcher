package com.financejobwatcher.notification;

import com.financejobwatcher.domain.model.JobPosting;

import java.time.format.DateTimeFormatter;

public final class SlackMessageFormatter {

    private static final DateTimeFormatter DEADLINE_FORMAT = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm");

    private SlackMessageFormatter() {
    }

    public static String format(JobPosting posting) {
        String keywords = posting.keywords().isEmpty() ? "미정" : String.join(" / ", posting.keywords());
        String deadline = posting.deadline() == null ? "미정" : posting.deadline().format(DEADLINE_FORMAT);
        String category = valueOrUnknown(posting.jobCategory());
        String career = valueOrUnknown(posting.careerType());
        String employment = valueOrUnknown(posting.employmentType());

        return "🚨 새로운 금융 IT 채용공고\n\n"
                + posting.company() + "\n"
                + posting.title() + "\n\n"
                + "직무: " + category + "\n"
                + "구분: " + career + " / " + employment + "\n"
                + "마감: " + deadline + "\n"
                + "키워드: " + keywords + "\n\n"
                + "공고보기: " + posting.url();
    }

    private static String valueOrUnknown(String value) {
        return value == null || value.isBlank() ? "미정" : value;
    }
}

