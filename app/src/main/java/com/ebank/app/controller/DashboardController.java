package com.ebank.app.controller;

import com.ebank.app.model.Account;
import com.ebank.app.model.Transaction;
import com.ebank.app.model.User;
import com.ebank.app.model.Loan;
import com.ebank.app.payload.DashboardResponse;

import com.ebank.app.repo.AccountRepository;
import com.ebank.app.repo.TransactionRepository;
import com.ebank.app.repo.UserRepository;
import com.ebank.app.repo.LoanRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin
public class DashboardController {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private AccountRepository accountRepo;

    @Autowired
    private TransactionRepository transactionRepo;

    @Autowired
    private LoanRepository loanRepo;     // ⭐ NEW

    // =========================== GET DASHBOARD BY EMAIL ========================
    @GetMapping("/email/{email}")
    public ResponseEntity<?> getDashboardByEmail(@PathVariable String email) {

        Optional<User> userOpt = userRepo.findByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body("User not found");
        }

        User user = userOpt.get();

        List<Account> accounts = accountRepo.findByUserId(user.getId());

        double totalBalance = accounts.stream()
                .mapToDouble(Account::getBalance)
                .sum();

        // ⭐ Collect loans for all user's accounts
        List<String> accountNumbers = accounts.stream()
                .map(Account::getAccountNumber)
                .collect(Collectors.toList());

        List<Loan> loans = accountNumbers.stream()
                .flatMap(acc -> loanRepo.findByAccountNumber(acc).stream())
                .collect(Collectors.toList());

        // Collect last 5 transactions
        List<Transaction> recentTransactions = accounts.stream()
                .flatMap(acc ->
                    transactionRepo
                        .findByAccountNumberOrSenderAccountNumberOrReceiverAccountNumber(
                            acc.getAccountNumber(),
                            acc.getAccountNumber(),
                            acc.getAccountNumber()
                        )
                        .stream()
                )
                .sorted(Comparator.comparing(Transaction::getDate).reversed())
                .limit(5)
                .collect(Collectors.toList());

        // Prepare response
        DashboardResponse res = new DashboardResponse();
        res.setName(user.getName());
        res.setEmail(user.getEmail());
        res.setAccounts(accounts);
        res.setTotalBalance(totalBalance);
        res.setRecentTransactions(recentTransactions);
        res.setLoans(loans);            // ⭐ ADDING LOANS TO DASHBOARD

        return ResponseEntity.ok(res);
    }

    // ======================= GET DASHBOARD BY ACCOUNT NUMBER ==================
    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<?> getDashboardByAccount(@PathVariable String accountNumber) {

        Optional<Account> accOpt = accountRepo.findByAccountNumber(accountNumber);
        if (accOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Account not found");
        }

        Account account = accOpt.get();
        User user = userRepo.findById(account.getUserId()).orElse(null);

        if (user == null) {
            return ResponseEntity.status(404).body("User not found");
        }

        List<Account> userAccounts = accountRepo.findByUserId(user.getId());

        double totalBalance = userAccounts.stream()
                .mapToDouble(Account::getBalance)
                .sum();

        // ⭐ Loans for this one account
        List<Loan> loans = loanRepo.findByAccountNumber(accountNumber);

        // Collect last 5 transactions
        List<Transaction> recentTransactions = transactionRepo
                .findByAccountNumberOrSenderAccountNumberOrReceiverAccountNumber(
                    accountNumber,
                    accountNumber,
                    accountNumber
                )
                .stream()
                .sorted(Comparator.comparing(Transaction::getDate).reversed())
                .limit(5)
                .collect(Collectors.toList());

        DashboardResponse res = new DashboardResponse();
        res.setEmail(user.getEmail());
        res.setName(user.getName());
        res.setAccounts(userAccounts);
        res.setTotalBalance(totalBalance);
        res.setRecentTransactions(recentTransactions);
        res.setLoans(loans);   // ⭐ ADDING LOANS TO RESPONSE

        return ResponseEntity.ok(res);
    }
}
