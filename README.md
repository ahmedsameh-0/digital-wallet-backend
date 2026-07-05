# Digital Wallet System

A production-ready digital wallet platform built with **Spring Boot** and **Angular** for secure, reliable, and scalable money transfers. The backend implements enterprise-grade patterns such as **idempotency**, **pessimistic locking**, **distributed rate limiting**, and **transactional consistency** to ensure data integrity under concurrent workloads.

---

# Overview

The system enables users to transfer money securely using multiple identifiers while preventing duplicate transactions and maintaining consistency across financial operations.

Core capabilities include:

* Secure authentication
* Wallet-to-wallet transfers
* Transaction history
* Financial dashboard
* Email notifications
* Distributed rate limiting
* Idempotent payment processing
* Concurrency-safe balance updates

---

# Architecture

```
Angular Client
      │
 REST API
      │
Spring Boot
      │
├── Authentication
├── Wallet Service
├── Transaction Service
├── Idempotency Layer
├── Rate Limiter
├── Notification Service
      │
 MySQL
      │
 Redis
```

---

# Core Features

## Authentication

* Stateless authentication using JWT (RS256)
* RSA public/private key cryptography for token signing and verification
* Secure authentication flow with asymmetric encryption
* Protected REST APIs using Spring Security

## Wallet Transactions

* Transfer money using:

  * Card Number
  * Mobile Number
  * Registered Email
* Balance validation
* Transaction history
* Email notifications

## Dashboard

* Current balance
* Monthly income
* Monthly expenses
* Recent transactions

## Transaction History

* Complete transaction records
* Detailed transfer information
* Chronological activity log

---

# Reliability

## Idempotency

Money transfer requests support **Idempotency Keys** to guarantee that the same request is processed only once, preventing duplicate transfers caused by retries, network failures, or client-side resubmissions.

## Pessimistic Locking

Critical balance updates use **Pessimistic Locking** to ensure consistency during concurrent transactions, preventing race conditions and double spending.

## Distributed Rate Limiting

API traffic is controlled using **Bucket4j** with **Redis**, providing:

* Per-IP throttling
* Protection against abuse
* Stable behavior under high traffic

---

# Security

* Spring Security
* JWT Authentication
* Password encryption
* Input validation
* Rate limiting
* Idempotency protection
* Pessimistic locking
* Transactional consistency

---

# Technology Stack

| Layer         | Technology               |
| ------------- | ------------------------ |
| Frontend      | Angular                  |
| Backend       | Spring Boot              |
| Security      | Spring Security, RSA JWT |
| Database      | MySQL                    |
| ORM           | Spring Data JPA          |
| Cache         | Redis                    |
| Rate Limiting | Bucket4j                 |
| Email         | Spring Mail              |
| Build Tool    | Maven                    |

---

# Request Lifecycle

```
Client Request
      │
Authentication
      │
Rate Limiter
      │
Idempotency Validation
      │
Start Database Transaction
      │
Acquire Pessimistic Lock
      │
Validate Balance
      │
Execute Transfer
      │
Persist Transaction
      │
Commit Transaction
      │
Send Notification
```

---

# Production Considerations

* ACID-compliant financial transactions
* Exactly-once request processing through idempotency
* Concurrency-safe balance updates
* Distributed API rate limiting
* Stateless authentication
* Horizontal scalability
* Fault-tolerant request handling

---

# Future Enhancements

* Apache Kafka for asynchronous event processing
* Outbox Pattern
* OpenTelemetry distributed tracing
* Prometheus and Grafana monitoring
* Docker & Kubernetes deployment
* GitHub Actions CI/CD
* Fraud detection
* Multi-currency wallet support
