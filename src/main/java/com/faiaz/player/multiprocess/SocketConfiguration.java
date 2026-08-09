package com.faiaz.player.multiprocess;

/**
 * Contains the TCP socket configuration used for communication
 * between the two player processes.
 *
 * Responsibilities:
 * - Defines the host address.
 * - Defines the TCP port.
 */
public final class SocketConfiguration {

    public static final String HOST = "localhost";
    public static final int PORT = 5000;

    private SocketConfiguration() {
    }
}