package com.example.websupport;

import com.example.contracts.Flag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.service.annotation.GetExchange;

import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * The switches from the admin panel. They are asked for every ten seconds in the background, so reading one never waits.
 * While the admin service is away the last known values count.
 */
public class Flags {

    /** Implemented by the admin service. */
    public interface Api {
        @GetExchange("/internal/flags")
        Map<Flag, Boolean> flags();
    }

    private static final Logger log = LoggerFactory.getLogger(Flags.class);

    private final Api api;
    private final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor(Thread.ofPlatform().name("flags").daemon().factory());
    private volatile Map<Flag, Boolean> known = Map.of();

    Flags(Api api) {
        this.api = api;
    }

    void start() {
        worker.scheduleWithFixedDelay(this::refresh, 0, 10, TimeUnit.SECONDS);
    }

    public boolean isOn(Flag flag) {
        return known.getOrDefault(flag, flag.byDefault());
    }

    private void refresh() {
        try {
            known = api.flags();
        } catch (RuntimeException ex) {
            log.debug("Could not read the flags: {}", ex.toString());
        }
    }

    void stop() {
        worker.shutdownNow();
    }
}
