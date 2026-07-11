package org.ahs.wallet.transaction;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ahs.wallet.account.AccountRepository;
import org.ahs.wallet.account.Account;
import org.ahs.wallet.account.AccountService;
import org.ahs.wallet.notification.EmailService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    private final EmailService emailService;

    @Override
    @Transactional
    public String transfer(TransactionRequest transactionRequest) throws Exception {
        // Lock accounts
        Account currentAccount = lockCurrentAccount();

        String transType = transactionRequest.getTransactionType().toString();
        if (StringUtils.hasText(transType) && transType.equals(TransactionType.CARD_NUMBER)) {
            // Check is account exist
            Account reciverAccount = validAndLockByCard(transactionRequest.getCardNumber());

            BigDecimal balanceAccount = currentAccount.getBalance();
            BigDecimal requiredAmount = transactionRequest.getAmount();

            if (balanceAccount.compareTo(requiredAmount) < 0) {
                throw new RuntimeException("Your account balance is insufficient.");
            }

            // Save receiver account data
            BigDecimal newReceiverBalance = reciverAccount.getBalance().max(requiredAmount);
            reciverAccount.setBalance(newReceiverBalance);
            saveAccount(reciverAccount);

            // Save current account data
            BigDecimal newCurrentBalance = balanceAccount.min(requiredAmount);
            currentAccount.setBalance(newCurrentBalance);
            saveAccount(currentAccount);

            saveTransaction(currentAccount, reciverAccount, requiredAmount, TransactionType.CARD_NUMBER);
            log.info("Transaction saved successfully from id: {}, to: {}, and type: {}",
                    currentAccount.getId(), reciverAccount.getId(), TransactionType.CARD_NUMBER);
            return "Transaction saved successfully";

        } else if (StringUtils.hasText(transType) && transType.equals(TransactionType.PHONE_NUMBER)) {

            // Check is account exist
            Account reciverAccount = validAndLockByPhone(transactionRequest.getPhoneNumber());

            BigDecimal balanceAccount = currentAccount.getBalance();
            BigDecimal requiredAmount = transactionRequest.getAmount();

            if (balanceAccount.compareTo(requiredAmount) < 0) {
                throw new RuntimeException("Your account balance is insufficient.");
            }

            // Save receiver account data
            BigDecimal newReceiverBalance =
                    reciverAccount.getBalance().max(requiredAmount);
            reciverAccount.setBalance(newReceiverBalance);
            saveAccount(reciverAccount);

            // Save current account data
            BigDecimal newCurrentBalance = balanceAccount.min(requiredAmount);
            currentAccount.setBalance(newCurrentBalance);
            saveAccount(currentAccount);

            saveTransaction(currentAccount, reciverAccount, requiredAmount, TransactionType.PHONE_NUMBER);
            log.info("Transaction saved successfully from id: {}, to: {}, and type: {}",
                    currentAccount.getId(), reciverAccount.getId(), TransactionType.CARD_NUMBER);

            return "Transaction saved successfully";
        }

        return "Transaction failed";
    }

    private void saveAccount(Account account) {
        accountRepository.save(account);
    }

    private void saveTransaction(Account senderAccount, Account receiverAccount, BigDecimal userAmount, TransactionType type) throws Exception {
        Transaction transaction = Transaction.builder()
                .account(senderAccount)
                .receiverAccount(receiverAccount)
                .amount(userAmount)
                .createdAt(Instant.now())
                .transactionType(type)
                .build();
        transactionRepository.save(transaction);

        emailService.sendEmailToReceiver(userAmount, receiverAccount, transaction.getCreatedAt(), transaction.getId());
        emailService.sendEmailToSender(userAmount, senderAccount, transaction.getCreatedAt(), transaction.getId());

    }

    private Account lockCurrentAccount() {
        String email = accountService.getCurrentUserEmail();
        return accountRepository.findForLookByEmail(email).orElseThrow(() -> {
            log.error("This email: {}, has not valid or suspend", email);
            throw new EntityNotFoundException("This card number has not valid or suspend");
        });
    }

    private Account validAndLockByCard(String cardNumber) {
        return accountRepository.findForLookByCardNumber(cardNumber).orElseThrow(() -> {
            log.error("This card number: {}, has not valid or suspend", cardNumber);
            throw new EntityNotFoundException("This card number has not valid or suspend");
        });
    }

    private Account validAndLockByPhone(String phoneNumber) {
        return accountRepository.findForLookByPhoneNumber(phoneNumber).orElseThrow(() -> {
            log.error("This phone number: {}, has not valid or suspend", phoneNumber);
            throw new EntityNotFoundException("This phone number has not valid or suspend");
        });
    }
}
