package com.financejobwatcher.collector;

import org.junit.jupiter.api.Test;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;

class HttpSaraminClientTest {

    @Test
    void buildsOfficialApiRequestWithSafeDefaults() {
        CapturingTransport transport = new CapturingTransport();
        HttpSaraminClient client = new HttpSaraminClient("test-key", URI.create("https://api.example.test/job-search"), transport);

        client.search("DB증권");

        assertThat(transport.uri.getScheme()).isEqualTo("https");
        assertThat(transport.uri.getHost()).isEqualTo("api.example.test");
        assertThat(transport.uri.getRawQuery())
                .contains("access-key=test-key")
                .contains("keywords=DB%EC%A6%9D%EA%B6%8C")
                .contains("sr=directhire")
                .contains("fields=expiration-date")
                .contains("count=110")
                .contains("sort=pd");
    }

    private static final class CapturingTransport implements SaraminHttpTransport {
        private URI uri;

        @Override
        public String get(URI uri) {
            this.uri = uri;
            return "{}";
        }
    }
}
