package com.example.contracts;

/** A message on Kafka. */
public interface Event {

    EventMeta meta();

    /** Messages with the same key are handled in order. */
    String key();
}
