package com.financejobwatcher.domain.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.List;

public record JobPosting(
        Source source,
        String company,
        String title,
        String jobCategory,
        String employmentType,
        String careerType,
        String description,
        List<String> keywords,
        java.time.LocalDateTime deadline,
        String url,
        String externalId,
        Instant collectedAt
) {

    public JobPosting {
        keywords = keywords == null ? List.of() : List.copyOf(keywords);
    }

    public JobIdentity identity() {
        if (externalId != null && !externalId.isBlank()) {
            return new JobIdentity(source, "external:" + externalId.trim());
        }
        return new JobIdentity(source, "url:" + sha256(normalizeUrl(url)));
    }

    public String searchableText() {
        return String.join(" ", valueOrEmpty(title), valueOrEmpty(jobCategory),
                valueOrEmpty(description), String.join(" ", keywords));
    }

    private static String normalizeUrl(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        try {
            java.net.URI uri = java.net.URI.create(value.trim());
            String query = java.util.Arrays.stream(uri.getQuery() == null ? new String[0] : uri.getQuery().split("&"))
                    .filter(parameter -> !parameter.toLowerCase(java.util.Locale.ROOT).startsWith("utm_"))
                    .sorted()
                    .reduce((left, right) -> left + "&" + right)
                    .orElse(null);
            return new java.net.URI(uri.getScheme(), uri.getAuthority(), uri.getPath(), query, null).toString();
        } catch (java.net.URISyntaxException | IllegalArgumentException exception) {
            return value.trim();
        }
    }

    private static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte item : digest) {
                result.append(String.format("%02x", item));
            }
            return result.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }

    private static String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }
}

