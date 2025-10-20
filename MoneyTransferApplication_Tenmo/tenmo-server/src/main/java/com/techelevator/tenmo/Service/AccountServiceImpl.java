package com.techelevator.tenmo.Service;

import com.techelevator.tenmo.dao.AccountDao;
import com.techelevator.tenmo.exception.DaoException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Service
public class AccountServiceImpl implements AccountService{


    private AccountDao accountDao;
    // Dependency injection
    public AccountServiceImpl(AccountDao accountDao) {
        this.accountDao = accountDao;
    }

    @Override
    public BigDecimal getBalance(int accountId){
        return accountDao.getBalance(accountId);
    }
    @Override
    public void withdraw(int accountId, BigDecimal amount){
        accountDao.withdraw(accountId, amount);
    }

    @Override
    public void deposit(int accountId, BigDecimal amount){
        accountDao.deposit(accountId, amount);
    }

    @Override
    public int getAccountIdFromUser(int userId){
        return accountDao.getAccountIdFromUser(userId);
    }

    @Override
    public String getUserNameFromAccountId(int accountId){
        try{
            return accountDao.getUserNameFromAccountId(accountId);
        }catch(DaoException ex){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

}
