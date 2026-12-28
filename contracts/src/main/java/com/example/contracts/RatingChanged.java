package com.example.contracts;

/** The average of all ratings a rider or driver received. */
public record RatingChanged(EventMeta meta, App role, Long userId, double average, long count) implements Event {

    public static RatingChanged of(App role, Long userId, double average, long count) {
        return new RatingChanged(EventMeta.of(Topics.RATING_CHANGED), role, userId, average, count);
    }

    @Override
    public String key() {
        return role + "-" + userId;
    }
}
