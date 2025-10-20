package com.techelevator.tenmo.controller;

import com.techelevator.tenmo.Service.AccountService;
import com.techelevator.tenmo.Service.TransferService;
import com.techelevator.tenmo.exception.DaoException;
import com.techelevator.tenmo.model.Transfer;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@PreAuthorize("isAuthenticated()")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService){
        this.accountService = accountService;
    }

    // Method to get current balance on the account
    @ResponseStatus(HttpStatus.FOUND)
    @GetMapping(path="/accounts")
    public BigDecimal getAccountBalance(@Valid @RequestParam int accountId){
        return accountService.getBalance(accountId);
    }

    @ResponseStatus(HttpStatus.FOUND)
    @GetMapping(path="/accounts/user")
    public int getAccountId(@Valid @RequestParam int userId){
        return accountService.getAccountIdFromUser(userId);
    }

    @ResponseStatus(HttpStatus.FOUND)
    @GetMapping(path="/accounts/username")
    public String getUserNameFromAccountId(@Valid @RequestParam int accountId){
        return accountService.getUserNameFromAccountId(accountId);
    }
}
