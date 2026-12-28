package com.example.kafkasupport;

import com.example.contracts.Event;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

/** Remembers which events were handled, because Kafka can deliver one twice. Needs the table {@code processed_event}. */
public class Inbox {

    private final JdbcClient db;

    Inbox(JdbcClient db) {
        this.db = db;
    }

    /** Returns false if the event was handled before. If the caller's transaction fails, the event counts as not handled. */
    @Transactional(propagation = Propagation.MANDATORY)
    public boolean isNew(Event event) {
        return db.sql("insert ignore into processed_event (event_id, processed_at) values (?, utc_timestamp(6))")
                .param(event.meta().eventId()).update() == 1;
    }

    @Scheduled(fixedDelay = 1, timeUnit = TimeUnit.HOURS)
    public void removeOld() {
        db.sql("delete from processed_event where processed_at < utc_timestamp(6) - interval 14 day limit 10000").update();
    }
}
