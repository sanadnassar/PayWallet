package com.progressoft.repository;
import com.progressoft.domain.Transaction;
import com.progressoft.domain.Wallet;

import java.util.List;

public interface TransactionRepository {
    void saveTransaction(Transaction transaction);
    List<Transaction> walletTransactions(Wallet wallet);
}
