package com.ebank.app.payload;

import lombok.Data;

import java.util.List;

import com.ebank.app.model.Account;
import com.ebank.app.model.Loan;
import com.ebank.app.model.Transaction;

@Data
public class DashboardResponse {

    private String name;
    private String email;
    private String role;

    private int totalAccounts;
    private double totalBalance;

    private List<Account> accounts;
    private List<Transaction> recentTransactions;
    private List<Loan> loans;

public List<Loan> getLoans() { return loans; }
public void setLoans(List<Loan> loans) { this.loans = loans; }



    private String message;
}
