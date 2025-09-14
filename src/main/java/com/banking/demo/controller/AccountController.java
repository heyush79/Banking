package com.banking.demo.controller;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.banking.demo.model.Account;
import com.banking.demo.service.AccountService;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // Create new account
    @PostMapping
    public Account createAccount(@RequestBody Account account) {
        return accountService.createAccount(account);
    }

    // Deposit
    @PostMapping("/{id}/deposit")
    public Account deposit(@PathVariable Long id, @RequestBody Map<String, BigDecimal> request) {
        return accountService.deposit(id, request.get("amount"));
    }

    // Withdraw
    @PostMapping("/{id}/withdraw")
    public Account withdraw(@PathVariable Long id, @RequestBody Map<String, BigDecimal> request) {
        return accountService.withdraw(id, request.get("amount"));
    }

    // Transfer
    @PostMapping("/transfer")
    public String transfer(@RequestBody Map<String, Object> request) {
        Long fromId = Long.valueOf(request.get("fromId").toString());
        Long toId = Long.valueOf(request.get("toId").toString());
        BigDecimal amount = new BigDecimal(request.get("amount").toString());

        return accountService.transfer(fromId, toId, amount);
    }
}
