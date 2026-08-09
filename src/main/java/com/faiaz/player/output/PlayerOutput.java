package com.faiaz.player.output;

import com.faiaz.player.domain.Player;

/**
 * Prints player execution results.
 */
public final class PlayerOutput {

    private PlayerOutput() {
    }

    public static void printProcessSummary(Player player) {
        System.out.println();
        System.out.printf("%s finished. sent=%d, received=%d, PID=%d%n", player.getName(), player.getSentMessageCount(), player.getReceivedMessageCount(), ProcessHandle.current().pid());
    }

    public static void printSameProcessSummary(Player initiator, Player responder) {
        System.out.println();
        System.out.println("Conversation completed.");

        printPlayerCounts(initiator);
        printPlayerCounts(responder);

        System.out.printf("Both players ran in process PID=%d%n", ProcessHandle.current().pid());
    }

    private static void printPlayerCounts(Player player) {
        System.out.printf("%s: sent=%d, received=%d%n", player.getName(), player.getSentMessageCount(), player.getReceivedMessageCount());
    }
}