package com.financejobwatcher.notification;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.financejobwatcher.domain.model.JobPosting;
import com.financejobwatcher.domain.port.JobNotifier;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public final class SlackNotifier implements JobNotifier {

    private final URI webhookUri;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public SlackNotifier(String webhookUrl) {
        this(URI.create(webhookUrl), HttpClient.newHttpClient(), new ObjectMapper());
    }

    SlackNotifier(URI webhookUri, HttpClient httpClient, ObjectMapper objectMapper) {
        this.webhookUri = webhookUri;
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public void notify(JobPosting posting) {
        try {
            String body = objectMapper.writeValueAsString(Map.of("text", SlackMessageFormatter.format(posting)));
            HttpRequest request = HttpRequest.newBuilder(webhookUri)
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new NotificationException("Slack webhook returned HTTP " + response.statusCode());
            }
        } catch (IOException exception) {
            throw new NotificationException("Could not send Slack notification", exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new NotificationException("Slack notification was interrupted", exception);
        }
    }
}

