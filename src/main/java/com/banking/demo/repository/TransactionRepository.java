package com.banking.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.banking.demo.model.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
}

