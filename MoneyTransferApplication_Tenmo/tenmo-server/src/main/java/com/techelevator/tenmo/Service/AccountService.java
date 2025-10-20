package com.techelevator.tenmo.Service;

import java.math.BigDecimal;

public interface AccountService {
    BigDecimal getBalance(int accountId);

    void withdraw(int accountId, BigDecimal amount);

    void deposit(int accountId, BigDecimal amount);

    int getAccountIdFromUser(int userId);
    String getUserNameFromAccountId(int accountId);

}
