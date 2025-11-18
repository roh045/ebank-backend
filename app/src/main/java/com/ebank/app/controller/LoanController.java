package com.ebank.app.controller;

import com.ebank.app.payload.*;
import com.ebank.app.model.*;
import com.ebank.app.repo.LoanRepository;
import com.ebank.app.utill.EMIUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/loans")
@CrossOrigin
public class LoanController {

    @Autowired
    private LoanRepository loanRepo;

    // ================= APPLY LOAN =====================
    @PostMapping("/apply")
    public ResponseEntity<?> applyLoan(@RequestBody LoanApplicationDTO dto) {

        if (dto.getAccountNumber() == null)
            return ResponseEntity.badRequest().body("Account number required");

        Loan loan = new Loan();
        loan.setAccountNumber(dto.getAccountNumber());
        loan.setLoanType(dto.getLoanType());
        loan.setPrincipal(dto.getPrincipal());
        loan.setTermMonths(dto.getTermMonths());

        double rate = dto.getAnnualInterestRate() != null ? dto.getAnnualInterestRate() : 10.0;
        loan.setAnnualInterestRate(rate);

        double emi = EMIUtil.calculateEMI(dto.getPrincipal(), rate, dto.getTermMonths());
        loan.setEmi(emi);
        loan.setOutstandingBalance(dto.getPrincipal());
        loan.setStatus(LoanStatus.PENDING);

        return ResponseEntity.ok(loanRepo.save(loan));
    }


    // ================ APPROVE OR REJECT LOAN =================
    @PutMapping("/approve/{loanId}")
    public ResponseEntity<?> approveLoan(
            @PathVariable Long loanId,
            @RequestBody ApproveLoanDTO dto
    ) {
        Loan loan = loanRepo.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found"));

        if (!dto.isApproved()) {
            loan.setStatus(LoanStatus.REJECTED);
            return ResponseEntity.ok(loanRepo.save(loan));
        }

        loan.setStatus(LoanStatus.APPROVED);
        loan.setApprovedBy(dto.getApprovedBy());
        loan.setApprovedAt(LocalDateTime.now());

        if (dto.getAnnualInterestRate() != null) {
            loan.setAnnualInterestRate(dto.getAnnualInterestRate());
            loan.setEmi(
                    EMIUtil.calculateEMI(
                            loan.getPrincipal(),
                            dto.getAnnualInterestRate(),
                            loan.getTermMonths()
                    )
            );
        }

        return ResponseEntity.ok(loanRepo.save(loan));
    }


    // ================== REPAY LOAN =====================
    @PostMapping("/repay/{loanId}")
    public ResponseEntity<?> repayLoan(
            @PathVariable Long loanId,
            @RequestBody LoanRepaymentDTO dto
    ) {
        Loan loan = loanRepo.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found"));

        if (loan.getStatus() != LoanStatus.APPROVED)
            return ResponseEntity.badRequest().body("Loan is not approved");

        double newBalance = loan.getOutstandingBalance() - dto.getAmount();
        loan.setOutstandingBalance(Math.max(0, newBalance));

        if (newBalance <= 0)
            loan.setStatus(LoanStatus.CLOSED);

        return ResponseEntity.ok(loanRepo.save(loan));
    }


    // ============== GET ALL LOANS OF ACCOUNT ===============
    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<List<Loan>> getLoans(@PathVariable String accountNumber) {
        return ResponseEntity.ok(loanRepo.findByAccountNumber(accountNumber));
    }


    // ============== GET SINGLE LOAN =========================
    @GetMapping("/{loanId}")
    public ResponseEntity<Loan> getLoan(@PathVariable Long loanId) {
        return ResponseEntity.ok(
                loanRepo.findById(loanId)
                        .orElseThrow(() -> new RuntimeException("Loan not found"))
        );
    }
}
