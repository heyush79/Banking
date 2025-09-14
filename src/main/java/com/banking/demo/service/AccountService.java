package com.banking.demo.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.banking.demo.model.Account;
import com.banking.demo.model.Transaction;
import com.banking.demo.repository.AccountRepository;
import com.banking.demo.repository.TransactionRepository;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    // Create new account
    public Account createAccount(Account account) {
        return accountRepository.save(account);
    }

    // Deposit
    @Transactional
    public Account deposit(Long accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        Transaction transaction = new Transaction(account, "DEPOSIT", amount, "SUCCESS", null);
        transactionRepository.save(transaction);

        return account;
    }

    // Withdraw
    @Transactional
    public Account withdraw(Long accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient funds");
        }

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        Transaction transaction = new Transaction(account, "WITHDRAW", amount, "SUCCESS", null);
        transactionRepository.save(transaction);

        return account;
    }

    // Transfer
    @Transactional
    public String transfer(Long fromId, Long toId, BigDecimal amount) {
        Account fromAccount = accountRepository.findById(fromId)
                .orElseThrow(() -> new RuntimeException("Source account not found"));

        Account toAccount = accountRepository.findById(toId)
                .orElseThrow(() -> new RuntimeException("Destination account not found"));

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient funds for transfer");
        }

        // Debit
        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        accountRepository.save(fromAccount);

        Transaction debitTxn = new Transaction(fromAccount, "TRANSFER", amount, "SUCCESS", null);
        transactionRepository.save(debitTxn);

        // Credit
        toAccount.setBalance(toAccount.getBalance().add(amount));
        accountRepository.save(toAccount);

        Transaction creditTxn = new Transaction(toAccount, "TRANSFER", amount, "SUCCESS", debitTxn.getTransactionId());
        transactionRepository.save(creditTxn);

        // Link back reference
        debitTxn.setReferenceId(creditTxn.getTransactionId());
        transactionRepository.save(debitTxn);

        return "Transfer successful";
    }
}

