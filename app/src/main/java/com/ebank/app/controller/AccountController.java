package com.ebank.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ebank.app.model.Account;
import com.ebank.app.model.User;
import com.ebank.app.payload.AccountRequest;
import com.ebank.app.repo.AccountRepository;
import com.ebank.app.repo.UserRepository;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@CrossOrigin
public class AccountController {

    @Autowired
    private AccountRepository accountRepo;

    @Autowired
    private UserRepository userRepo;


    // ====================== CREATE ACCOUNT ======================
    @PostMapping
    public ResponseEntity<?> createAccount(@RequestBody AccountRequest req) {

        User user = userRepo.findById(req.getUserId()).orElse(null);

        if (user == null) {
            return ResponseEntity.status(404).body("User not found");
        }

        Account acc = new Account();
        acc.setUserId(req.getUserId());
        acc.setAccountType(req.getAccountType());
        acc.setBalance(req.getInitialDeposit());

        // Generate a unique 12-digit account number
        acc.setAccountNumber(generateAccountNumber());

        accountRepo.save(acc);

        return ResponseEntity.ok("Account created successfully");
    }


    // ====================== GET USER ACCOUNTS ======================
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserAccounts(@PathVariable Long userId) {
        List<Account> accounts = accountRepo.findByUserId(userId);
        return ResponseEntity.ok(accounts);
    }


    // ====================== GET ALL ACCOUNTS ======================
    @GetMapping
    public ResponseEntity<?> getAllAccounts() {
        return ResponseEntity.ok(accountRepo.findAll());
    }


    // ====================== DELETE ACCOUNT ======================
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAccount(@PathVariable Long id) {

        if (!accountRepo.existsById(id)) {
            return ResponseEntity.status(404).body("Account not found");
        }

        accountRepo.deleteById(id);
        return ResponseEntity.ok("Account deleted successfully");
    }


    // ====================== ACCOUNT NUMBER GENERATOR ======================
    private String generateAccountNumber() {
        long number = (long) (Math.random() * 900000000000L) + 100000000000L;
        return String.valueOf(number);
    }
}
