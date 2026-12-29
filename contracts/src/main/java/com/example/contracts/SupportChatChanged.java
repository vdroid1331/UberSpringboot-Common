package com.example.contracts;

/**
 * Something new in a support chat.
 *
 * @param messageId empty while the assistant is still writing. {@code body} then has everything written so far, so a lost event does no harm
 * @param sender    {@code USER}, {@code ASSISTANT}, {@code STAFF} or {@code SYSTEM}
 */
public record SupportChatChanged(EventMeta meta, Long conversationId, Long userId, String status, Long messageId, String sender, String body) implements Event {

    public static SupportChatChanged of(Long conversationId, Long userId, String status, Long messageId, String sender, String body) {
        return new SupportChatChanged(EventMeta.of(Topics.SUPPORT_CHAT), conversationId, userId, status, messageId, sender, body);
    }

    public static SupportChatChanged draft(Long conversationId, Long userId, String body) {
        return of(conversationId, userId, "ASSISTANT", null, "ASSISTANT", body);
    }

    @Override
    public String key() {
        return userId.toString();
    }
}
