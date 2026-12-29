package com.example.kafkasupport;

import com.example.contracts.CurrencyCode;
import com.example.contracts.GeoPoint;
import com.example.contracts.RideAnswered;
import com.example.contracts.RideOffersChanged;
import com.example.contracts.ServiceType;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class KafkaSupportTest {

    private final JsonMapper json = JsonMapper.builder().build();

    @Test
    void eventsSurviveTheTripThroughJson() {
        RideOffersChanged offer = RideOffersChanged.open(1L, List.of(2L), new GeoPoint(28.6, 77.2), new GeoPoint(28.7, 77.3), 25000L, Instant.now(),
                new RideOffersChanged.Details(ServiceType.RIDE, List.of(new GeoPoint(28.65, 77.25)), 120, null, null, CurrencyCode.INR));
        assertThat(json.readValue(json.writeValueAsString(offer), RideOffersChanged.class)).isEqualTo(offer);
        assertThat(json.writeValueAsString(offer)).contains("\"type\":\"ride.offers\"", "\"version\":1", "\"occurredAt\":\"20").doesNotContain("\"key\"");
    }

    @Test
    void aNewerProducerMayAddFields() {
        String newer = json.writeValueAsString(RideAnswered.of(true, 1L, 2L)).replace("{\"meta\"", "{\"added\":1,\"meta\"");
        assertThat(json.readValue(newer, RideAnswered.class).driverId()).isEqualTo(2L);
    }

    @Test
    void waitsForTheDatabaseButNotForABadMessage() {
        assertThat(KafkaSupportAutoConfiguration.isTemporary(new RuntimeException(new DataAccessResourceFailureException("down")))).isTrue();
        assertThat(KafkaSupportAutoConfiguration.isTemporary(new IllegalStateException())).isFalse();
    }
}
