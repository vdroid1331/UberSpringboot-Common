package com.example.kafkasupport;

public class KafkaUnavailableException extends RuntimeException {

    KafkaUnavailableException(Throwable cause) {
        super("Kafka did not accept the message", cause);
    }
}
