package com.ebank.app.repo;

import com.ebank.app.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByAccountNumber(String accountNumber);

    List<Transaction> findBySenderAccountNumber(String sender);

    List<Transaction> findByReceiverAccountNumber(String receiver);

    // BEST METHOD → covers all cases
    List<Transaction> findByAccountNumberOrSenderAccountNumberOrReceiverAccountNumber(
            String accountNum,
            String sender,
            String receiver
    );
}

