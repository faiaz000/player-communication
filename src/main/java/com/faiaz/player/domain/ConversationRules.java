package com.faiaz.player.domain;

import java.util.Objects;

/**
 * Contains the shared rules used during a player conversation.
 *
 * Responsibilities:
 * - Defines the message limit and default initial message.
 * - Creates reply messages by appending the sender's next message count.
 */
public final class ConversationRules {

    public static final int MESSAGE_LIMIT = 10;
    public static final String DEFAULT_INITIAL_MESSAGE = "Hello";

    private ConversationRules() {
    }

    /**
     * Creates a reply from the received message and next sent-message count.
     *
     * @param receivedMessage      received message
     * @param nextSentMessageCount next message count of the replying player
     * @return concatenated reply message
     */
    public static String createReply(String receivedMessage, int nextSentMessageCount) {
        Objects.requireNonNull(receivedMessage, "Received message must not be null");

        return receivedMessage + nextSentMessageCount;
    }
}