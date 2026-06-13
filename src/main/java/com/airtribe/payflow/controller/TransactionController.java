package com.airtribe.payflow.controller;

import com.airtribe.payflow.entity.Transaction;
import com.airtribe.payflow.service.ITransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transactions")
@Tag(name = "Transactions", description = "Record money transfers between users")
public class TransactionController {

    @Autowired
    private ITransactionService transactionService;

    @PostMapping
    @Operation(summary = "Send money from one user to another")
    public ResponseEntity<Transaction> sendMoney(@RequestBody Transaction transaction) {
        return ResponseEntity.ok(transactionService.sendMoney(transaction));
    }

    @GetMapping
    @Operation(summary = "List all transactions")
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }
}
