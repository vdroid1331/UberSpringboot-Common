package com.example.kafkasupport;

import com.example.contracts.AdminAction;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Records what staff do. The entry is saved in the same transaction as the change, so neither can exist without the other,
 * and the admin service keeps it for good.
 */
public class AuditLog {

    private final Outbox outbox;

    AuditLog(Outbox outbox) {
        this.outbox = outbox;
    }

    /** @param target what it is about, for example {@code driver:12} */
    public Entry entry(Long actorId, String action, String target) {
        return new Entry(actorId, action, target);
    }

    public final class Entry {

        private final Long actorId;
        private final String action;
        private final String target;
        private final Map<String, AdminAction.Change> changes = new LinkedHashMap<>();
        private String note;

        private Entry(Long actorId, String action, String target) {
            this.actorId = actorId;
            this.action = action;
            this.target = target;
        }

        /** Never pass on a phone number, a document number or a secret: the log cannot be changed later. */
        public Entry change(String name, Object before, Object after) {
            if (!Objects.equals(before, after)) {
                changes.put(name, new AdminAction.Change(before, after));
            }
            return this;
        }

        public Entry note(String text) {
            this.note = text;
            return this;
        }

        /** Needs the transaction of the change. */
        public void save() {
            outbox.add(AdminAction.of(actorId, action, target, changes, note));
        }
    }
}
