package com.airtribe.payflow.service;

import com.airtribe.payflow.entity.Transaction;

import java.util.List;

public interface ITransactionService {
    Transaction sendMoney(Transaction transaction);
    List<Transaction> getAllTransactions();
}
