package org.ahs.wallet.account;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ahs.wallet.exception.RecordNotFoundException;
import org.ahs.wallet.transaction.Transaction;
import org.ahs.wallet.transaction.TransactionMapper;
import org.ahs.wallet.transaction.TransactionRepository;
import org.ahs.wallet.transaction.TransactionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;

    @Override
    public BigDecimal getAccountBalance() {
        Account currentAccount = getCurrentAccount();
        BigDecimal accountBalance = currentAccount.getBalance();
        log.info("The current Balance is {}", accountBalance);
        return accountBalance;
    }

    @Override
    public Page<TransactionResponse> getTransactions(int pageNum, int pageSize, boolean isDesc, String sortBy, String search) {
        Account currentAccount = getCurrentAccount();
        Sort sort = isDesc
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(pageNum, pageSize, sort);
        Page<Transaction> transactions = transactionRepository.findAll(pageable);
        if (transactions.isEmpty()) {
            log.error("There are no transactions for user {}", currentAccount.getEmail());
            throw new RuntimeException("No transactions found");
        }
        return transactions.map(transactionMapper::toDTO);
    }

    @Override
    public Account getAccountDetails() {
        return getCurrentAccount();
    }

    @Override
    public Account getCurrentAccount() {
        String currentUserEmail = getCurrentUserEmail();
        Account currentAccount = accountRepository.findByEmail(currentUserEmail).orElseThrow(() -> {
            log.error("Account with Email {}, doesn't Exist", currentUserEmail);
            return new RecordNotFoundException("Account with Email " + currentUserEmail + "doesn't Exist");
        });
        log.info("This is current account {}", currentAccount);
        return currentAccount;
    }

    @Override
    public String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }
}
