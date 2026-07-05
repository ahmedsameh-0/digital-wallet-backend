package org.ahs.wallet.account;

import org.ahs.wallet.transaction.TransactionResponse;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService {

    BigDecimal getAccountBalance();

    List<TransactionResponse> getTransactions();

    Account getAccountDetails();
}
