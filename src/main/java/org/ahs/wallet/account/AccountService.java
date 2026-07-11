package org.ahs.wallet.account;

import org.ahs.wallet.transaction.TransactionResponse;
import org.springframework.data.domain.Page;
import java.math.BigDecimal;

public interface AccountService {
    BigDecimal getAccountBalance();
    Page<TransactionResponse> getTransactions(int pageNum, int pageSize, boolean isDesc, String sortBy, String search);
    Account getAccountDetails();
    Account getCurrentAccount();
    String getCurrentUserEmail();
}
