package com.faiaz.player.application;

import com.faiaz.player.communication.DirectMessageSender;
import com.faiaz.player.domain.Player;
import com.faiaz.player.output.PlayerOutput;

/**
 * Starts the player communication  in a single Java process.
 *
 * It creates two players, connects them and starts the conversation
 * through the initiator.
 */
public final class SameProcessMain {

    public static void main(String[] args) {
        Player initiator = new Player("Player-1", true);
        Player responder = new Player("Player-2", false);

        initiator.setMessageSender(new DirectMessageSender(initiator, responder));

        responder.setMessageSender(new DirectMessageSender(responder, initiator));

        System.out.println("Process ID: " + ProcessHandle.current().pid());

        String initialMessage = args.length > 0 ? args[0] : null;

        initiator.startConversation(initialMessage);
        PlayerOutput.printSameProcessSummary(initiator, responder);


    }



}