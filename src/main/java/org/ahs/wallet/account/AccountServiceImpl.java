package org.ahs.wallet.account;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ahs.wallet.exception.RecordNotFoundException;
import org.ahs.wallet.transaction.TransactionMapper;
import org.ahs.wallet.transaction.TransactionResponse;
import org.ahs.wallet.common.SecurityUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final TransactionMapper transactionMapper;

    @Override
    public BigDecimal getAccountBalance() {
        Account currentAccount = getCurrentAccount();
        BigDecimal accountBalance = currentAccount.getBalance();
        log.info("The current Balance is {}", accountBalance);
        return accountBalance;
    }

    @Override
    public List<TransactionResponse> getTransactions() {
        Account currentAccount = getCurrentAccount();
        List<TransactionResponse> transactionResponses = currentAccount.getTransactions()
                .stream()
                .map(transactionMapper::toDTO)
                .collect(Collectors.toList());

        if (transactionResponses.isEmpty()) {
            log.error("There is no Transactions for this user with Email {}", currentAccount);
            throw new RuntimeException("No transactions for this user");
        }
        return transactionResponses;
    }

    @Override
    public Account getAccountDetails() {
        return getCurrentAccount();
    }

    private Account getCurrentAccount() {
        String currentUserEmail = SecurityUtils.getCurrentUserEmail();
        Account currentAccount = accountRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> {
                    log.error("Account with Email {}, doesn't Exist", currentUserEmail);
                    return new RecordNotFoundException("Account with Email " + currentUserEmail + "doesn't Exist");
                });
        log.info("This is current account {}", currentAccount);
        return currentAccount;
    }
}
