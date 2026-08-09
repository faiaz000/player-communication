# Player Communication

## Overview

This project implements the player communication exercise using pure Java and Maven.

The solution supports two execution modes:

- **Same Process** – both `Player` instances run in the same Java process and communicate through direct method calls.
- **Separate Processes** – each `Player` runs in its own Java process (different PID) and communicates using TCP sockets.

The same `Player` class is reused in both implementations. Only the communication mechanism changes.

---

## Project Structure

```text
src
└── main
    └── java
        └── com.faiaz.player
            ├── application
            │   ├── PlayerOutput.java
            │   └── SameProcessMain.java
            ├── communication
            │   ├── DirectMessageSender.java
            │   └── SocketMessageSender.java
            ├── domain
            │   ├── ConversationRules.java
            │   ├── MessageSender.java
            │   └── Player.java
            └── multiprocess
                ├── Player1Process.java
                ├── Player2Process.java
                └── SocketConfiguration.java
```

---

## Class Responsibilities

| Class | Responsibility |
|------|----------------|
| `Player` | Represents a player, manages the conversation, tracks sent/received message counts, and checks the stop condition. |
| `MessageSender` | Defines how messages are delivered. |
| `DirectMessageSender` | Delivers messages directly between players in the same Java process. |
| `SocketMessageSender` | Delivers messages through a TCP socket. |
| `ConversationRules` | Stores shared conversation rules and helper methods. |
| `SameProcessMain` | Starts the same-process implementation. |
| `Player1Process` | Starts Player-1 (initiator) in a separate Java process. |
| `Player2Process` | Starts Player-2 (responder) in a separate Java process. |
| `SocketConfiguration` | Stores the TCP host and port configuration. |
| `PlayerOutput` | Prints the conversation summary. |

---

## Design

The solution uses a single reusable `Player` class for both execution modes.

Communication is abstracted through the `MessageSender` interface.

```text
                MessageSender
                     │
         ┌───────────┴───────────┐
         │                       │
DirectMessageSender     SocketMessageSender
```

### Same Process

```text
Player-1
    │
DirectMessageSender
    │
Player-2
```

### Separate Processes

```text
Player-1 Process
        │
SocketMessageSender
        │
     TCP Socket
        │
SocketMessageSender
        │
Player-2 Process
```

Only the communication mechanism changes. The player logic remains the same.

---

## Behaviour

1. Two players are created.
2. Player-1 (initiator) sends the initial message.
3. When a player receives a message, it appends its next sent-message counter and sends it back.
4. The conversation ends after the initiator has sent 10 messages and received 10 messages.
5. Both implementations terminate gracefully.

Example:

```text
Player-1 sent: Hello
Player-2 sent: Hello1
Player-1 sent: Hello12
Player-2 sent: Hello122
...
```

---

## Requirements

- Java 21
- Maven 3.9 or later

---

## Build

```bash
mvn clean compile
```

---

## Running

### Same Process

```bash
./run.sh same
```

With a custom initial message:

```bash
./run.sh same "Hello World"
```

Windows PowerShell:

```powershell
.\run.ps1 same
```

---

### Separate Processes

```bash
./run.sh multi
```

With a custom initial message:

```bash
./run.sh multi "Hello World"
```

Windows PowerShell:

```powershell
.\run.ps1 multi
```

---

## Design Decisions

- A single `Player` class is reused in both implementations.
- Communication is separated from player logic using the `MessageSender` interface.
- Direct method calls are used for communication in the same-process implementation.
- TCP sockets are used for communication in the separate-process implementation.
- The implementation uses only the Java Standard Library and Maven.

---

## Author

Faiaz Sharaf Uddin