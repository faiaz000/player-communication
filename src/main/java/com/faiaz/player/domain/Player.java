package com.faiaz.player.domain;

import java.util.Objects;

/**
 * Represents a player that can send messages to and receive messages from another player.
 *
 * Responsibilities:
 * - Tracks sent and received message counts.
 * - Creates replies according to the conversation rules.
 * - Starts and stops the conversation when acting as the initiator.
 */
public final class Player {

    private final String name;
    private final boolean initiator;

    private MessageSender messageSender;

    private int sentMessageCount;
    private int receivedMessageCount;

    /**
     * Creates a player.
     *
     * @param name      player name
     * @param initiator whether this player starts the conversation
     */
    public Player(String name, boolean initiator) {
        this.name = Objects.requireNonNull(name, "Player name must not be null");
        this.initiator = initiator;
    }

    /**
     * Sets the mechanism used to send messages.
     *
     * @param messageSender message sender implementation
     */
    public void setMessageSender(MessageSender messageSender) {
        this.messageSender = Objects.requireNonNull(messageSender, "Message sender must not be null");
    }

    /**
     * Starts the conversation with the provided message.
     *
     * @param initialMessage initial message, or the default when null or blank
     */
    public void startConversation(String initialMessage) {
        if (!initiator) {
            throw new IllegalStateException("Only the initiator can start the conversation");
        }

        String message = initialMessage == null || initialMessage.isBlank() ? ConversationRules.DEFAULT_INITIAL_MESSAGE : initialMessage;

        send(message);
    }

    /**
     * Processes a received message and sends a reply when required.
     *
     * @param receivedMessage received message
     */
    public void receive(String receivedMessage) {
        receivedMessageCount++;

        if (hasCompletedConversation()) {
            return;
        }

        int nextSentMessageCount = sentMessageCount + 1;

        String reply = ConversationRules.createReply(receivedMessage, nextSentMessageCount);

        send(reply);
    }

    private void send(String message) {
        ensureMessageSenderConfigured();

        sentMessageCount++;

        messageSender.send(message);
    }

    /**
     * Checks whether the initiator reached the stop condition.
     *
     * @return true when the conversation is complete
     */
    public boolean hasCompletedConversation() {
        return initiator && sentMessageCount == ConversationRules.MESSAGE_LIMIT && receivedMessageCount == ConversationRules.MESSAGE_LIMIT;
    }

    private void ensureMessageSenderConfigured() {
        if (messageSender == null) {
            throw new IllegalStateException("Message sender is not configured for " + name);
        }
    }


    public String getName() {
        return name;
    }

    public int getSentMessageCount() {
        return sentMessageCount;
    }

    public int getReceivedMessageCount() {
        return receivedMessageCount;
    }
}