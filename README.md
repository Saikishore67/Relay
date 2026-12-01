# Relay

**A lightweight message broker built from scratch in Java.**

Relay is a custom message broker developed using core Java, designed to explore the internals of messaging systems and distributed infrastructure.

The project aims to understand how applications communicate asynchronously through producers, consumers, and a central message broker, without relying on existing messaging frameworks.

## Why Relay?

Modern distributed applications rely on message brokers to enable asynchronous communication between independent services.

Instead of simply using existing solutions like Apache Kafka or RabbitMQ, Relay takes a ground-up approach to understanding how these systems work internally.

## Project Roadmap

Relay is being developed in three major versions:

### V1 — Core Message Broker
- TCP-based client-server communication.
- Custom binary communication protocol.
- Producers and consumers.
- Topic-based messaging.
- Concurrent client connections.
- In-memory message storage.

### V2 — Persistence and Reliability
- Append-only message logs.
- Persistent message storage.
- Message offsets.
- Consumer groups.
- Acknowledgements and delivery guarantees.
- Broker recovery.

### V3 — Performance and Scalability
- Message batching.
- Backpressure handling.
- Performance optimizations.
- Monitoring and metrics.
- Java client SDK.
- Multi-broker architecture and replication exploration.

## Technology Stack

- **Language:** Java
- **Networking:** Java Sockets (TCP)
- **Storage:** Java I/O and NIO
- **Concurrency:** Java Concurrency APIs
- **Deployment:** Docker (planned)

## Project Goals

Through Relay, the goal is to gain hands-on experience with:

- Network programming and communication protocols.
- Multithreading and concurrency.
- Data structures and message management.
- Disk-based storage and recovery.
- Distributed systems fundamentals.
- Performance optimization and system design.

## Current Status

Relay is currently in its initial development phase, focusing on TCP communication and establishing the foundations of its messaging protocol.

## Disclaimer

Relay is an educational systems-engineering project and is not intended to replace production-grade message brokers.

---

**Relay — Building messaging infrastructure from the ground up.**