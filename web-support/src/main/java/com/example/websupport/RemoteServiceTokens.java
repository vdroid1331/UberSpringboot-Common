package com.example.websupport;

import com.example.contracts.ServiceToken;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.time.Instant;

/** Gets a service token from auth and reuses it until shortly before it expires. */
class RemoteServiceTokens implements ServiceTokenSource {

    private final RestClient auth;
    private ServiceToken current;

    RemoteServiceTokens(String authUrl, String serviceName, String secret) {
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory();
        requestFactory.setReadTimeout(Duration.ofSeconds(5));
        this.auth = RestClient.builder().baseUrl(authUrl).requestFactory(requestFactory)
                .defaultHeaders(headers -> headers.setBasicAuth(serviceName, secret)).build();
    }

    @Override
    public synchronized String token() {
        if (current == null || current.expiresAt().isBefore(Instant.now().plusSeconds(30))) {
            try {
                current = auth.post().uri("/internal/token").retrieve().body(ServiceToken.class);
            } catch (RestClientException ex) {
                // Not a RestClientException any more, so it is never mistaken for an answer from the service being called
                throw new IllegalStateException("Auth did not issue a service token", ex);
            }
        }
        return current.token();
    }
}
