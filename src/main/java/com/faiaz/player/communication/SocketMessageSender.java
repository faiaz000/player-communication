package com.faiaz.player.communication;

import com.faiaz.player.domain.MessageSender;

import java.io.PrintWriter;
import java.util.Objects;

/**
 * Sends messages through a TCP socket output stream.
 *
 * Responsibilities:
 * - Logs outgoing messages.
 * - Writes messages to the connected player process.
 * - Detects socket output errors.
 */
public final class SocketMessageSender implements MessageSender {

    private final String playerName;
    private final PrintWriter writer;

    /**
     * Creates a socket-based message sender.
     *
     * @param playerName name of the player sending messages
     * @param writer     writer connected to the other player process
     */
    public SocketMessageSender(String playerName, PrintWriter writer) {
        this.playerName = Objects.requireNonNull(playerName, "Player name must not be null");

        this.writer = Objects.requireNonNull(writer, "PrintWriter must not be null");
    }

    /**
     * Logs and sends a message to the other player process.
     *
     * @param message message to send
     */
    @Override
    public void send(String message) {
        System.out.printf("%s sent: %s%n", playerName, message);

        writer.println(message);

        if (writer.checkError()) {
            throw new IllegalStateException("Failed to send message through the socket");
        }
    }
}