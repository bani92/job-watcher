package com.financejobwatcher.collector;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public final class HttpSaraminClient implements SaraminClient {

    private final String accessKey;
    private final URI endpoint;
    private final SaraminHttpTransport transport;

    public HttpSaraminClient(String accessKey) {
        this(accessKey, URI.create("https://oapi.saramin.co.kr/job-search"), new JavaSaraminHttpTransport());
    }

    HttpSaraminClient(String accessKey, URI endpoint, SaraminHttpTransport transport) {
        if (accessKey == null || accessKey.isBlank()) {
            throw new IllegalArgumentException("Saramin access key is required");
        }
        this.accessKey = accessKey;
        this.endpoint = endpoint;
        this.transport = transport;
    }

    @Override
    public String search(String keyword) {
        String query = "access-key=" + encode(accessKey)
                + "&keywords=" + encode(keyword)
                + "&sr=directhire"
                + "&fields=expiration-date"
                + "&count=110"
                + "&sort=pd";
        return transport.get(URI.create(endpoint + "?" + query));
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private static final class JavaSaraminHttpTransport implements SaraminHttpTransport {
        private final HttpClient httpClient = HttpClient.newHttpClient();

        @Override
        public String get(URI uri) {
            HttpRequest request = HttpRequest.newBuilder(uri)
                    .header("Accept", "application/json")
                    .GET()
                    .build();
            try {
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                if (response.statusCode() < 200 || response.statusCode() >= 300) {
                    throw new CollectorException("Saramin API returned HTTP " + response.statusCode());
                }
                return response.body();
            } catch (java.io.IOException exception) {
                throw new CollectorException("Could not call Saramin API", exception);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new CollectorException("Saramin API call was interrupted", exception);
            }
        }
    }
}
