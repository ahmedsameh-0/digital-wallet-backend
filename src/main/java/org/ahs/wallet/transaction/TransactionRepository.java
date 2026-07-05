package org.ahs.wallet.transaction;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select id from Transaction t where t.id=:id")
    Optional<Transaction> findForLook(String id);
}
