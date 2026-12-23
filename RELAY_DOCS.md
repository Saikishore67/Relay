
# MiniKafka — TCP Communication Protocol (Phase 1)

## 1. Overview

This document describes the TCP communication protocol implemented in Phase 1 of MiniKafka.

The current implementation establishes a persistent TCP connection between a client and server, allowing the exchange of multiple messages using a custom length-prefixed framing mechanism.

The server currently operates as an echo server, returning every valid message received from the client.

## 2. Transport Layer

- **Transport Protocol:** TCP
- **Server Port:** 9090
- **Connection Model:** Persistent connection
- **Communication:** Full-duplex TCP connection

A client establishes a TCP connection with the server. Multiple messages can be exchanged over the same connection without reconnecting for every message.

## 3. Message Framing

TCP provides a continuous byte stream and does not preserve application-level message boundaries.

To identify individual messages, MiniKafka uses a length-prefixed framing mechanism.

Each message consists of two parts:

| Component | Size | Description |
|---|---:|---|
| Length Header | 4 bytes | Specifies the payload length |
| Payload | N bytes | Contains the actual message |

### Frame Structure

```text
+----------------------+----------------------+
|     Length Header    |       Payload        |
|       4 Bytes        |       N Bytes        |
+----------------------+----------------------+