package org.ahs.wallet.account;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByCardNumber(String cardNumber);

    Optional<Account> findByPhoneNumber(String cardNumber);

    Optional<Account> findByEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select email from Account a where a.email=:email")
    Optional<Account> findForLookByEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select email from Account a where a.card_number=:cardNumber")
    Optional<Account> findForLookByCardNumber(String cardNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select email from Account a where a.phone_number=:phoneNumber")
    Optional<Account> findForLookByPhoneNumber(String phoneNumber);
}
