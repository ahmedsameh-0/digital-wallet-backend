package org.ahs.wallet.idempotency;

import jakarta.persistence.*;

@Entity
@Table(name = "idempotency_records")
public class Idempotency {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "idempotency_key", nullable = false, unique = true)
    private String idempotencyKey;

    @Column(name = "request_hash", nullable = false)
    private String requestHash;

    @Column(name = "response_body", nullable = false)
    private String response;
}
