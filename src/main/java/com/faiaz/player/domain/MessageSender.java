package com.faiaz.player.domain;

/**
 * Defines how a message is delivered to another player.
 *
 * Responsibilities:
 * - Provides a common contract for sending messages.
 * - Allows different communication implementations without changing the Player logic.
 */

@FunctionalInterface
public interface MessageSender {

    void send(String message);
}