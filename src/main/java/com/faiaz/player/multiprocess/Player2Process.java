package com.faiaz.player.multiprocess;

import com.faiaz.player.output.PlayerOutput;
import com.faiaz.player.communication.SocketMessageSender;
import com.faiaz.player.domain.Player;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Runs Player-2 as the Client  in a separate Java process.
 *
 * This process opens a TCP server socket, waits for Player-1 to connect,
 * receives messages from Player-1 and forwards them to the shared
 * Player domain object.
 */
public final class Player2Process {

    public static void main(String[] args) {
        long processId = ProcessHandle.current().pid();

        System.out.printf("Player-2 started. PID=%d, waiting on port %d...%n", processId, SocketConfiguration.PORT);

        try (
                ServerSocket serverSocket = new ServerSocket(SocketConfiguration.PORT);

                Socket socket = serverSocket.accept();

                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

                PrintWriter writer = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8)
        ) {
            System.out.println("Player-1 connected.");

            Player responder = new Player("Player-2", false);

            /*
             * When Player-2 sends a message, is written on the socket.
             */
            responder.setMessageSender(new SocketMessageSender(responder.getName(), writer));

            String receivedMessage;

            /*
             * The loop ends when Player-1 closes its socket after reaching
             * the stop condition.
             */
            while ((receivedMessage = reader.readLine()) != null) {
                responder.receive(receivedMessage);
            }

            PlayerOutput.printProcessSummary(responder);

        } catch (IOException exception) {
            System.err.println("Player-2 communication failed: " + exception.getMessage());
        }
    }

}