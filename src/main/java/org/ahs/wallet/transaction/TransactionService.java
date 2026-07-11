package org.ahs.wallet.transaction;

public interface TransactionService {

    String transfer(TransactionRequest transactionRequest) throws Exception;
}
