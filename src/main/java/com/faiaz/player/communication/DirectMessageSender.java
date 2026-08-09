package com.faiaz.player.communication;

import com.faiaz.player.domain.MessageSender;
import com.faiaz.player.domain.Player;

import java.util.Objects;

/**
 * Delivers messages directly between two Player instances
 * running in the same Java process.
 *
 * Responsibilities:
 * - Delivers messages through direct method calls.
 * - Logs each outgoing message.
 */
public final class DirectMessageSender implements MessageSender {

    private final Player sender;
    private final Player receiver;

    /**
     * Creates a direct message sender.
     *
     * @param sender   player sending the message
     * @param receiver player receiving the message
     */
    public DirectMessageSender(Player sender, Player receiver) {
        this.sender = Objects.requireNonNull(
                sender,
                "Sender must not be null"
        );

        this.receiver = Objects.requireNonNull(
                receiver,
                "Receiver must not be null"
        );
    }

    /**
     * Logs and delivers the message directly to the receiver.
     *
     * @param message message to deliver
     */
    @Override
    public void send(String message) {
        System.out.printf(
                "%s sent: %s%n",
                sender.getName(),
                message
        );

        receiver.receive(message);
    }
}