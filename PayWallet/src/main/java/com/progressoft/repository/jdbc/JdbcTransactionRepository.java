package com.progressoft.repository.jdbc;
import com.progressoft.repository.TransactionRepository; // to implement the interface
import com.progressoft.repository.jdbc.utils.DatabaseConfig; // to establish connection
import com.progressoft.domain.Transaction; // to use transaction methods

import java.sql.*;

public class JdbcTransactionRepository { // implements TransactionRepository
    @Override
    public void saveTransaction(Transaction transaction) {
        String SQLStatement = "INSERT INTO TRANSACTIONS"
    }



}
