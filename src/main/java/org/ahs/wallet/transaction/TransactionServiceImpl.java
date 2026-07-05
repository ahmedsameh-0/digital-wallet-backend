package org.ahs.wallet.transaction;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ahs.wallet.account.AccountRepository;
import org.ahs.wallet.account.Account;
import org.ahs.wallet.idempotency.IdempotencyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final IdempotencyRepository idempotencyRepository;

    @Override
    @Transactional
    public String transfer(TransactionRequest transactionRequest) {
        String phoneNumber = transactionRequest.getPhoneNumber();
        String cardNumber = transactionRequest.getCardNumber();
        String transType = transactionRequest.getTransactionType().toString();

        if (transType != null && transType.equals(TransactionType.CARD_NUMBER)) {
            Account account = checkIsCardValid(cardNumber);
            idempotencyRepository.findByIdempotencyKey()
            BigDecimal balanceAccount = account.getBalance();
            BigDecimal userAmount = transactionRequest.getAmount();

            if (balanceAccount.compareTo(userAmount) < 0) {
                throw new RuntimeException("Your account balance is insufficient.");
            }
            BigDecimal newBalance = balanceAccount.min(userAmount);
            saveAccount(newBalance);
            saveTransaction(account, userAmount, TransactionType.CARD_NUMBER);
            log.info("Transaction saved successfully with id: {}, and type: {}",
                    account.getId(), TransactionType.CARD_NUMBER);

            return "Transaction saved successfully";
        } else if (transType != null && transType.equals(TransactionType.PHONE_NUMBER)) {
            Account account = checkIsPhoneNoValid(phoneNumber);
            BigDecimal balanceAccount = account.getBalance();
            BigDecimal userAmount = transactionRequest.getAmount();

            if (balanceAccount.compareTo(userAmount) < 0) {
                throw new RuntimeException("Your account balance is insufficient.");
            }
            BigDecimal newBalance = balanceAccount.min(userAmount);
            saveAccount(newBalance);
            saveTransaction(account, userAmount, TransactionType.PHONE_NUMBER);
            log.info("Transaction saved successfully with id: {}, and type: {}",
                    account.getId(), TransactionType.PHONE_NUMBER);

            return "Transaction successfully";
        }
        return "Transaction failed";
    }

    private void saveAccount(BigDecimal newBalance) {
        Account account = Account.builder()
                .balance(newBalance)
                .build();
        accountRepository.save(account);
    }

    private void saveTransaction(Account account, BigDecimal userAmount, TransactionType type) {
        Transaction transaction = Transaction.builder()
                .account(account)
                .amount(userAmount)
                .createdAt(Instant.now())
                .transactionType(type)
                .build();
        transactionRepository.save(transaction);
    }

    private Account checkIsCardValid(String cardNumber) {
        return accountRepository.findByCardNumber(cardNumber).orElseThrow(() -> {
            log.error("This card number: {}, has not valid or suspend", cardNumber);
            throw new EntityNotFoundException("This card number has not valid or suspend");
        });
    }

    private Account checkIsPhoneNoValid(String phoneNumber) {
        return accountRepository.findByPhoneNumber(phoneNumber).orElseThrow(() -> {
            log.error("This phone number: {}, has not valid or suspend", phoneNumber);
            throw new EntityNotFoundException("This phone number has not valid or suspend");
        });
    }
}
