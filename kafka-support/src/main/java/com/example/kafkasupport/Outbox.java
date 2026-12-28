package com.example.kafkasupport;

import com.example.contracts.Event;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Saves events in the caller's transaction and sends them to Kafka right after it, so an event is sent if and only if
 * the change was saved. After a crash an event can be sent twice, which consumers handle with {@link Inbox}.
 * Needs the table {@code outbox}.
 */
public class Outbox {

    private static final Logger log = LoggerFactory.getLogger(Outbox.class);
    private static final int BATCH = 50;

    private record Row(long id, String topic, String eventKey, String payload) {
    }

    private final JdbcClient db;
    private final EventSender sender;
    private final JsonMapper json;
    private final TransactionTemplate transaction;
    private final boolean relay;
    /** One run at a time, and at most one more waiting. */
    private final ThreadPoolExecutor worker = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new ArrayBlockingQueue<>(1),
            Thread.ofPlatform().name("outbox").daemon().factory(), new ThreadPoolExecutor.DiscardPolicy());

    Outbox(JdbcClient db, EventSender sender, JsonMapper json, PlatformTransactionManager transactions, boolean relay) {
        this.db = db;
        this.sender = sender;
        this.json = json;
        this.relay = relay;
        this.transaction = new TransactionTemplate(transactions);
        // Otherwise reading the unsent rows would block others from adding new ones
        this.transaction.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void add(Event event) {
        db.sql("insert into outbox (topic, event_key, payload, created_at) values (?, ?, ?, utc_timestamp(6))")
                .params(event.meta().type(), event.key(), json.writeValueAsString(event)).update();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                wake();
            }
        });
    }

    /** Also picks up what was left after a crash or while Kafka was down. */
    @Scheduled(fixedDelay = 1000)
    public void wake() {
        if (relay) {
            worker.execute(this::sendAll);
        }
    }

    @Scheduled(fixedDelay = 1, timeUnit = TimeUnit.HOURS)
    public void removeOld() {
        db.sql("delete from outbox where sent_at < utc_timestamp(6) - interval 7 day limit 10000").update();
    }

    private void sendAll() {
        try {
            while (Boolean.TRUE.equals(transaction.execute(status -> sendBatch()))) {
                log.debug("More events are waiting");
            }
        } catch (RuntimeException ex) {
            log.warn("Could not send events, trying again: {}", ex.toString());
        }
    }

    /** Returns whether there may be more. Several copies of a service take turns, because the rows are locked. */
    private boolean sendBatch() {
        List<Row> rows = db.sql("select id, topic, event_key, payload from outbox where sent_at is null order by id limit " + BATCH + " for update")
                .query(Row.class).list();
        for (Row row : rows) {
            try {
                sender.send(row.topic(), row.eventKey(), row.payload());
            } catch (KafkaUnavailableException ex) {
                log.warn("Kafka did not accept event {}, trying again: {}", row.id(), ex.getCause().toString());
                return false; // keeps the order
            }
            db.sql("update outbox set sent_at = utc_timestamp(6) where id = ?").param(row.id()).update();
        }
        return rows.size() == BATCH;
    }

    void stop() {
        worker.shutdown();
    }
}
