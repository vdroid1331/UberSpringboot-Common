package com.example.websupport;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.io.IOException;
import java.net.ConnectException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ServiceClientsTest {

    interface Api {
        @GetExchange("/x")
        String read();

        @PostExchange("/x")
        String create();
    }

    private final AtomicInteger calls = new AtomicInteger();

    private Api client(Supplier<String> answer) {
        Api target = new Api() {
            public String read() {
                calls.incrementAndGet();
                return answer.get();
            }

            public String create() {
                return read();
            }
        };
        return ServiceClients.protect(Api.class, target, "test");
    }

    private static RuntimeException lostConnection() {
        return new ResourceAccessException("lost", new IOException("connection reset"));
    }

    @Test
    void readIsRepeatedUntilItWorks() {
        Api api = client(() -> {
            if (calls.get() < 3) {
                throw lostConnection();
            }
            return "ok";
        });
        assertThat(api.read()).isEqualTo("ok");
        assertThat(calls).hasValue(3);
    }

    @Test
    void createIsNotRepeatedWhenItMayHaveArrived() {
        Api api = client(() -> {
            throw lostConnection();
        });
        assertThatThrownBy(api::create).isInstanceOf(ServiceUnavailableException.class);
        assertThat(calls).hasValue(1);
    }

    @Test
    void createIsRepeatedWhenItNeverConnected() {
        Api api = client(() -> {
            throw new ResourceAccessException("refused", new ConnectException());
        });
        assertThatThrownBy(api::create).isInstanceOf(ServiceUnavailableException.class);
        assertThat(calls).hasValue(3);
    }

    @Test
    void clientErrorsReachTheCallerAndDoNotOpenTheBreaker() {
        Api api = client(() -> {
            throw new HttpClientErrorException(HttpStatus.NOT_FOUND);
        });
        for (int i = 0; i < 20; i++) {
            assertThatThrownBy(api::read).isInstanceOf(HttpClientErrorException.class);
        }
        assertThat(calls).hasValue(20);
    }

    @Test
    void repeatedFailuresOpenTheBreaker() {
        Api api = client(() -> {
            throw lostConnection();
        });
        for (int i = 0; i < 5; i++) {
            assertThatThrownBy(api::create).isInstanceOf(ServiceUnavailableException.class);
        }
        assertThatThrownBy(api::create).isInstanceOf(ServiceUnavailableException.class);
        assertThat(calls).hasValue(5);
    }
}
