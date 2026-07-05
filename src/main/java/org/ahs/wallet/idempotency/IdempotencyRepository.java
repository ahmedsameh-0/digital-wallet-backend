package org.ahs.wallet.idempotency;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IdempotencyRepository extends JpaRepository<Idempotency, String> {

    Optional<Idempotency> findByIdempotencyKey(String key);
}
