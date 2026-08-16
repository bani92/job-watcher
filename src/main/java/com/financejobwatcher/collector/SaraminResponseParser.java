package com.financejobwatcher.collector;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.financejobwatcher.domain.model.JobPosting;
import com.financejobwatcher.domain.model.Source;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class SaraminResponseParser {

    private final ObjectMapper objectMapper;

    public SaraminResponseParser() {
        this(new ObjectMapper());
    }

    SaraminResponseParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public ParseResult parse(String responseBody, Instant collectedAt) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            if (root.has("code")) {
                throw new CollectorException("Saramin API error " + root.path("code").asText() + ": "
                        + root.path("message").asText());
            }

            JsonNode jobs = root.path("jobs").path("job");
            if (jobs.isMissingNode() || jobs.isNull()) {
                return new ParseResult(List.of(), List.of());
            }

            List<JobPosting> postings = new ArrayList<>();
            List<String> warnings = new ArrayList<>();
            if (jobs.isArray()) {
                for (JsonNode job : jobs) {
                    parseOne(job, collectedAt, postings, warnings);
                }
            } else {
                parseOne(jobs, collectedAt, postings, warnings);
            }
            return new ParseResult(postings, warnings);
        } catch (CollectorException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new CollectorException("Could not parse Saramin response", exception);
        }
    }

    private void parseOne(JsonNode job, Instant collectedAt, List<JobPosting> postings, List<String> warnings) {
        boolean active = job.path("active").isBoolean()
                ? job.path("active").asBoolean()
                : job.path("active").asInt(0) == 1;
        if (!active) {
            return;
        }
        try {
            String id = requiredField(job, "id");
            String url = requiredField(job, "url");
            JsonNode companyNode = job.path("company").path("detail").path("name");
            if (companyNode.isMissingNode()) {
                companyNode = job.path("company").path("name");
            }
            String company = requiredValue(companyNode, "company.name");
            JsonNode position = job.path("position");
            String title = requiredValue(position.path("title"), "position.title");
            String jobCategory = firstText(position, "job-mid-code", "job-code");
            String employmentType = textOrNull(position.path("job-type").path("name"));
            String careerType = textOrNull(position.path("experience-level").path("name"));
            List<String> keywords = splitKeywords(job.path("keyword").asText(""));
            LocalDateTime deadline = parseDeadline(job.path("expiration-date").asText(null));

            postings.add(new JobPosting(
                    Source.SARAMIN,
                    company,
                    title,
                    jobCategory,
                    employmentType,
                    careerType,
                    null,
                    keywords,
                    deadline,
                    url,
                    id,
                    collectedAt
            ));
        } catch (RuntimeException exception) {
            warnings.add("공고 파싱 실패: " + exception.getMessage());
        }
    }

    private static String requiredField(JsonNode parent, String fieldName) {
        return requiredValue(parent.path(fieldName), fieldName);
    }

    private static String requiredValue(JsonNode value, String fieldName) {
        String text = textOrNull(value);
        if (text == null) {
            throw new IllegalArgumentException(fieldName + " is missing");
        }
        return text;
    }

    private static String firstText(JsonNode parent, String... fieldNames) {
        return Arrays.stream(fieldNames)
                .map(field -> textOrNull(parent.path(field).path("name")))
                .filter(value -> value != null)
                .findFirst()
                .orElse(null);
    }

    private static String textOrNull(JsonNode value) {
        if (value == null || value.isMissingNode() || value.isNull()) {
            return null;
        }
        String text = value.asText().trim();
        return text.isEmpty() ? null : text;
    }

    private static List<String> splitKeywords(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(keyword -> !keyword.isEmpty())
                .toList();
    }

    private static LocalDateTime parseDeadline(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return OffsetDateTime.parse(value).toLocalDateTime();
    }

    public record ParseResult(List<JobPosting> postings, List<String> warnings) {
        public ParseResult {
            postings = List.copyOf(postings);
            warnings = List.copyOf(warnings);
        }
    }
}
