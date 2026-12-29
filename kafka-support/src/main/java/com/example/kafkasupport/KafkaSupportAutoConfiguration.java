package com.example.kafkasupport;

import com.example.contracts.Topics;
import javax.sql.DataSource;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.RecoverableDataAccessException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.converter.StringJacksonJsonMessageConverter;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.util.backoff.FixedBackOff;
import tools.jackson.databind.json.JsonMapper;

import java.util.stream.Stream;

/** Listeners receive event records. A message that keeps failing goes to the topic's dead-letter topic. */
@AutoConfiguration(afterName = {"org.springframework.boot.jdbc.autoconfigure.JdbcClientAutoConfiguration",
        "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration"})
@EnableScheduling
public class KafkaSupportAutoConfiguration {

    private static final int PARTITIONS = 3;

    @Bean
    EventSender eventSender(KafkaTemplate<String, String> kafka, JsonMapper json) {
        return new EventSender(kafka, json);
    }

    @Bean
    StringJacksonJsonMessageConverter eventConverter(JsonMapper json) {
        return new StringJacksonJsonMessageConverter(json);
    }

    @Bean
    @ConditionalOnMissingBean(CommonErrorHandler.class)
    DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, String> kafka) {
        // A negative partition lets Kafka choose one
        DefaultErrorHandler handler = new DefaultErrorHandler(new DeadLetterPublishingRecoverer(kafka,
                (message, ex) -> new TopicPartition(message.topic() + Topics.DEAD_LETTER, -1)), new FixedBackOff(500, 3));
        handler.setBackOffFunction((message, ex) -> isTemporary(ex) ? new FixedBackOff(1000, FixedBackOff.UNLIMITED_ATTEMPTS) : null);
        return handler;
    }

    /** While the database, Redis or Kafka is away, waiting is right: the message itself is fine. */
    static boolean isTemporary(Throwable ex) {
        for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
            if (cause instanceof TransientDataAccessException || cause instanceof DataAccessResourceFailureException
                    || cause instanceof RecoverableDataAccessException || cause instanceof CannotCreateTransactionException
                    || cause instanceof KafkaUnavailableException) {
                return true;
            }
        }
        return false;
    }

    @Bean
    KafkaAdmin.NewTopics topics() {
        Stream<NewTopic> kept = Stream.of(Topics.USER_REGISTERED, Topics.DRIVER_PROFILE, Topics.RIDE_REQUESTED, Topics.RIDE_CANDIDATES,
                Topics.RIDE_OFFERS, Topics.RIDE_ACCEPTED, Topics.RIDE_DECLINED, Topics.RIDE_STATUS, Topics.RIDE_UPDATED, Topics.DRIVER_TRIP, Topics.BUSINESS_CHANGED,
                        Topics.PAYMENT_REQUESTED, Topics.PAYMENT_STATUS, Topics.RATING_CHANGED,
                        Topics.ACCOUNT_STATUS, Topics.ADMIN_ACTION)
                .flatMap(name -> Stream.of(name, name + Topics.DEAD_LETTER))
                .map(name -> TopicBuilder.name(name).partitions(PARTITIONS).build());
        // Old positions are worthless, and chats should not stay in Kafka
        Stream<NewTopic> shortLived = Stream.of(Topics.DRIVER_POSITION, Topics.DRIVER_POSITION + Topics.DEAD_LETTER, Topics.DRIVER_LOCATION, Topics.SUPPORT_CHAT, Topics.RIDE_CHAT)
                .map(name -> TopicBuilder.name(name).partitions(PARTITIONS).config("retention.ms", "600000").build());
        return new KafkaAdmin.NewTopics(Stream.concat(kept, shortLived).toArray(NewTopic[]::new));
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(JdbcClient.class)
    @ConditionalOnBean(DataSource.class)
    static class WithDatabase {

        @Bean(destroyMethod = "stop")
        Outbox outbox(JdbcClient db, EventSender sender, JsonMapper json, PlatformTransactionManager transactions,
                      @Value("${outbox.relay:true}") boolean relay) {
            return new Outbox(db, sender, json, transactions, relay);
        }

        @Bean
        AuditLog auditLog(Outbox outbox) {
            return new AuditLog(outbox);
        }

        @Bean
        @ConditionalOnProperty("inbox.enabled")
        Inbox inbox(JdbcClient db) {
            return new Inbox(db);
        }
    }
}
