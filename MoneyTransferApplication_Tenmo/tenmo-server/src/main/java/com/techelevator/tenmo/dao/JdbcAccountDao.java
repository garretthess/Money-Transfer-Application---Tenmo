package com.techelevator.tenmo.dao;

import com.techelevator.tenmo.exception.DaoException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class JdbcAccountDao implements AccountDao{
    private final JdbcTemplate jdbcTemplate;
    public JdbcAccountDao (JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Override
    public BigDecimal getBalance(int accountId){
        BigDecimal balance = null;
        String sql = "SELECT balance FROM account WHERE account_id = ?;";
        try{
            balance = jdbcTemplate.queryForObject(sql, BigDecimal.class, accountId);
        }catch(DaoException ex){
            throw new DaoException("Could not connect to the database", ex);
        }
        return balance;
    }

    @Override
    public void deposit(int accountId, BigDecimal amount){
        String sql = "UPDATE account SET balance = ? WHERE account_id = ?;";
        BigDecimal newBalance = getBalance(accountId).add(amount);
        try{
            jdbcTemplate.update(sql, newBalance, accountId);
        } catch(DaoException ex){
            throw new DaoException("Could not connect to the database", ex);
        }
    }

    @Override
    public void withdraw(int accountId, BigDecimal amount){
        String sql = "UPDATE account SET balance = ? WHERE account_id = ?;";
        BigDecimal newBalance = getBalance(accountId).subtract(amount);
        try{
            jdbcTemplate.update(sql, newBalance, accountId);
        } catch(DaoException ex){
            throw new DaoException("Could not connect to the database", ex);
        }
    }

    @Override
    public int getAccountIdFromUser(int userId) {
        int accountId = 0;
        String sql = "SELECT account_id FROM account WHERE user_id = ?;";
        try {
            accountId = jdbcTemplate.queryForObject(sql, int.class, userId);
        } catch(DaoException ex){
            throw new DaoException("Could not connect to the database", ex);
        }
        return accountId;
    }

    @Override
    public String getUserNameFromAccountId(int accountId){
        String userName = "";
        String sql = "SELECT username FROM tenmo_user INNER JOIN account ON tenmo_user.user_id = account.user_id "+
                "WHERE account_id = ?;";
        try{
            userName = jdbcTemplate.queryForObject(sql, String.class, accountId);
        }catch(DaoException ex){
            throw new DaoException("Could not find the user by the provided name", ex);
        }
        return userName;
    }
}
