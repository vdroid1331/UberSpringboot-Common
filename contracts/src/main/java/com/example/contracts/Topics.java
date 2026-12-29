package com.example.contracts;

/** Kafka topics. Messages about the same ride or driver share a key, so they stay in order. */
public final class Topics {

    public static final String USER_REGISTERED = "user.registered";
    public static final String DRIVER_PROFILE = "driver.profile";
    /** Positions as drivers send them. */
    public static final String DRIVER_POSITION = "driver.position";
    /** Positions of drivers on a ride, for their rider. */
    public static final String DRIVER_LOCATION = "driver.location";
    public static final String RIDE_REQUESTED = "ride.requested";
    public static final String RIDE_CANDIDATES = "ride.candidates";
    public static final String RIDE_OFFERS = "ride.offers";
    public static final String RIDE_ACCEPTED = "ride.accepted";
    public static final String RIDE_DECLINED = "ride.declined";
    public static final String RIDE_STATUS = "ride.status";
    /** Anything else about a ride that the apps show. */
    public static final String RIDE_UPDATED = "ride.updated";
    /** Where a driver goes next, and with whom. */
    public static final String DRIVER_TRIP = "driver.trip";
    /** What riders and drivers write to each other. */
    public static final String RIDE_CHAT = "ride.chat";
    public static final String BUSINESS_CHANGED = "business.changed";

    public static final String PAYMENT_REQUESTED = "payment.requested";
    public static final String PAYMENT_STATUS = "payment.status";
    public static final String RATING_CHANGED = "rating.changed";
    public static final String ACCOUNT_STATUS = "account.status";
    /** Messages and unfinished answers of support chats, for the person who is chatting. */
    public static final String SUPPORT_CHAT = "support.chat";
    /** What staff did, for the audit log. */
    public static final String ADMIN_ACTION = "admin.action";

    /** Added to a topic's name for messages that could not be handled. */
    public static final String DEAD_LETTER = ".dlt";

    private Topics() {
    }
}
