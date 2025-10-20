package com.techelevator.tenmo.dao;

import java.math.BigDecimal;

public interface AccountDao {

    BigDecimal getBalance(int accountId);

    void deposit(int accountId, BigDecimal amount);

    void withdraw(int accountId, BigDecimal amount);

    int getAccountIdFromUser(int userId);
    String getUserNameFromAccountId(int accountId);
}
