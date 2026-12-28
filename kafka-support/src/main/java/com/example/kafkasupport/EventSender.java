package com.example.kafkasupport;

import com.example.contracts.Event;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** Sends events directly. For a change in the database use {@link Outbox}, so the two cannot get out of step. */
public class EventSender {

    private static final Logger log = LoggerFactory.getLogger(EventSender.class);

    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;

    EventSender(KafkaTemplate<String, String> kafka, JsonMapper json) {
        this.kafka = kafka;
        this.json = json;
    }

    /** Returns once Kafka has the event. */
    public void send(Event event) {
        send(event.meta().type(), event.key(), json.writeValueAsString(event));
    }

    /** Does not wait. For positions, where the next one replaces a lost one. */
    public void sendAndForget(Event event) {
        kafka.send(event.meta().type(), event.key(), json.writeValueAsString(event)).whenComplete((result, ex) -> {
            if (ex != null) {
                log.warn("Lost a {} event: {}", event.meta().type(), ex.toString());
            }
        });
    }

    void send(String topic, String key, String payload) {
        try {
            kafka.send(topic, key, payload).get(10, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new KafkaUnavailableException(ex);
        } catch (ExecutionException | TimeoutException ex) {
            throw new KafkaUnavailableException(ex);
        }
    }
}
