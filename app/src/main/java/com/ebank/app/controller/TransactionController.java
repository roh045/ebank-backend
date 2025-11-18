package com.ebank.app.controller;

import com.ebank.app.model.Account;
import com.ebank.app.model.Transaction;
import com.ebank.app.payload.TransactionRequest;
import com.ebank.app.repo.AccountRepository;
import com.ebank.app.repo.TransactionRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Optional;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin
public class TransactionController {

    @Autowired
    private AccountRepository accountRepo;

    @Autowired
    private TransactionRepository transactionRepo;

    // ==================== DEPOSIT ====================
    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(@RequestBody TransactionRequest req) {

        Optional<Account> accOpt = accountRepo.findByAccountNumber(req.getAccountNumber());

        if (accOpt.isEmpty())
            return ResponseEntity.status(404).body("Account not found");

        Account acc = accOpt.get();

        acc.setBalance(acc.getBalance() + req.getAmount());
        accountRepo.save(acc);

        Transaction t = new Transaction();
        t.setSenderAccountNumber(req.getAccountNumber());
        t.setType("DEPOSIT");
        t.setAmount(req.getAmount());
        t.setDate(new Date());
        transactionRepo.save(t);

        return ResponseEntity.ok("Deposit successful");
    }

    // ==================== WITHDRAW ====================
    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(@RequestBody TransactionRequest req) {

        Optional<Account> accOpt = accountRepo.findByAccountNumber(req.getAccountNumber());

        if (accOpt.isEmpty())
            return ResponseEntity.status(404).body("Account not found");

        Account acc = accOpt.get();

        if (acc.getBalance() < req.getAmount())
            return ResponseEntity.status(400).body("Insufficient balance");

        acc.setBalance(acc.getBalance() - req.getAmount());
        accountRepo.save(acc);

        Transaction t = new Transaction();
        t.setSenderAccountNumber(req.getAccountNumber());
        t.setAmount(req.getAmount());
        t.setType("WITHDRAW");
        t.setDate(new Date());
        transactionRepo.save(t);

        return ResponseEntity.ok("Withdraw successful");
    }

    // ==================== TRANSFER ====================
    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody TransactionRequest req) {

        Optional<Account> senderOpt = accountRepo.findByAccountNumber(req.getAccountNumber());
        Optional<Account> receiverOpt = accountRepo.findByAccountNumber(req.getReceiverAccountNumber());

        if (senderOpt.isEmpty() || receiverOpt.isEmpty()) {
            return ResponseEntity.status(404).body("One or both accounts not found");
        }

        Account sender = senderOpt.get();
        Account receiver = receiverOpt.get();

        if (sender.getBalance() < req.getAmount()) {
            return ResponseEntity.badRequest().body("Insufficient balance");
        }

        // update balance
        sender.setBalance(sender.getBalance() - req.getAmount());
        receiver.setBalance(receiver.getBalance() + req.getAmount());

        accountRepo.save(sender);
        accountRepo.save(receiver);

        // log transaction
        Transaction t = new Transaction();
        t.setSenderAccountNumber(req.getAccountNumber());
        t.setReceiverAccountNumber(req.getReceiverAccountNumber());
        t.setAmount(req.getAmount());
        t.setType("TRANSFER");
        t.setDate(new Date());
        transactionRepo.save(t);

        return ResponseEntity.ok("Transfer successful");
    }


    // ==================== GET TRANSACTIONS BY ACCOUNT ====================
    @GetMapping("/{accountNumber}")
    public ResponseEntity<?> getTransactions(@PathVariable String accountNumber) {
        return ResponseEntity.ok(transactionRepo.findBySenderAccountNumber(accountNumber));
    }
}
