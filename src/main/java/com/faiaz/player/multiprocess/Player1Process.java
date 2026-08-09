package com.faiaz.player.multiprocess;

import com.faiaz.player.output.PlayerOutput;
import com.faiaz.player.communication.SocketMessageSender;
import com.faiaz.player.domain.Player;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Runs Player-1 as the initiator in a separate Java process.
 *
 * This process connects to Player-2 through TCP, starts the conversation
 * and closes the connection after the initiator has sent and received
 * the configured number of messages.
 */
public final class Player1Process {

    public static void main(String[] args) {
        long processId = ProcessHandle.current().pid();

        System.out.printf("Player-1 started. PID=%d%n", processId);

        try (
                Socket socket = new Socket(SocketConfiguration.HOST, SocketConfiguration.PORT);

                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

                PrintWriter writer = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8)
        ) {
            Player initiator = new Player("Player-1", true);

            /*
             * When Player-1 sends a message, write it to the socket.
             */
            initiator.setMessageSender(new SocketMessageSender(initiator.getName(), writer));

            String initialMessage = args.length > 0 ? args[0] : null;

            initiator.startConversation(initialMessage);

            while (!initiator.hasCompletedConversation()) {
                String receivedMessage = reader.readLine();

                if (receivedMessage == null) {
                    throw new IOException("Connection closed before the conversation completed");
                }

                initiator.receive(receivedMessage);
            }

            PlayerOutput.printProcessSummary(initiator);

            /*
             * Leaving the try-with-resources block closes the client socket.
             * Player-2 then receives end-of-stream and exits gracefully.
             */

        } catch (IOException exception) {
            System.err.println("Player-1 communication failed: " + exception.getMessage());
        }
    }

}